#!/usr/bin/env python3
"""Consistency checks for the app's string resources.

  tools/i18n_check.py            check English fragments against engine Tr.t(...) calls, and every translation against English
  tools/i18n_check.py --lang fr  restrict the translation check to one language

Checks: duplicate keys, engine default text == English resource, same keys in every language,
same printf placeholders, plural 'other' present, unescaped apostrophes, empty values.
"""
import re, sys, glob, os
import xml.etree.ElementTree as ET

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..')
RES = os.path.join(ROOT, 'app/src/main/res')
LANGS = ['fr', 'de', 'es', 'it', 'pt-rBR']
PH = re.compile(r'%(?:\d+\$)?[-#+ 0,(]*\d*(?:\.\d+)?[sdfxXc%n]')

def android_unescape(s):
    out, i = [], 0
    while i < len(s):
        c = s[i]
        if c == '\\' and i + 1 < len(s):
            n = s[i + 1]
            out.append({'n': '\n', 't': '\t', "'": "'", '"': '"', '\\': '\\', '@': '@', '?': '?'}.get(n, n)); i += 2
        else:
            out.append(c); i += 1
    return ''.join(out)

def raw_text(el):
    return (el.text or '') + ''.join(ET.tostring(c, encoding='unicode') for c in el)

def load(folder):
    """-> (strings{name:raw}, plurals{name:{qty:raw}}, errors[])"""
    strings, plurals, errs = {}, {}, []
    for f in sorted(glob.glob(os.path.join(folder, 'strings*.xml'))):
        try:
            root = ET.parse(f).getroot()
        except ET.ParseError as e:
            errs.append(f'{os.path.basename(f)}: XML parse error: {e}'); continue
        for el in root:
            n = el.get('name')
            if el.tag == 'string':
                if n in strings or n in plurals: errs.append(f'duplicate key {n} ({os.path.basename(f)})')
                strings[n] = raw_text(el)
            elif el.tag == 'plurals':
                if n in strings or n in plurals: errs.append(f'duplicate key {n} ({os.path.basename(f)})')
                plurals[n] = {i.get('quantity'): raw_text(i) for i in el.findall('item')}
    return strings, plurals, errs

def apostrophes_ok(raw):
    if len(raw) >= 2 and raw[0] == '"' and raw[-1] == '"': return True
    return not re.search(r"(?<!\\)'", raw)

def kt_literal(src, i):
    """src[i] == '"'; returns (value, next_index) for a simple Kotlin string literal (no templates handled beyond \\$)."""
    assert src[i] == '"'
    j, out = i + 1, []
    while j < len(src):
        c = src[j]
        if c == '\\':
            n = src[j + 1]
            if n == 'u': out.append(chr(int(src[j + 2:j + 6], 16))); j += 6; continue
            out.append({'n': '\n', 't': '\t', '"': '"', '\\': '\\', '$': '$', "'": "'"}.get(n, n)); j += 2; continue
        if c == '"': return ''.join(out), j + 1
        out.append(c); j += 1
    raise ValueError('unterminated string')

def engine_calls():
    calls = []
    for f in glob.glob(os.path.join(ROOT, 'engine/src/main/kotlin/chess/engine/*.kt')):
        src = open(f).read()
        for m in re.finditer(r'Tr\.t\(\s*"', src):
            try:
                k, i = kt_literal(src, m.end() - 1)
                rest = src[i:]
                mm = re.match(r'\s*,\s*', rest)
                if not mm: continue
                j = i + mm.end()
                if src[j] != '"': continue
                en, _ = kt_literal(src, j)
                calls.append((os.path.basename(f), k, en))
            except Exception as e:
                calls.append((os.path.basename(f), '?', f'PARSE ERROR {e}'))
    return calls

def main():
    only = sys.argv[sys.argv.index('--lang') + 1] if '--lang' in sys.argv else None
    problems = 0
    def bad(msg):
        nonlocal problems; problems += 1; print('PROBLEM:', msg)

    en_s, en_p, errs = load(os.path.join(RES, 'values'))
    for e in errs: bad(e)
    print(f'English: {len(en_s)} strings, {len(en_p)} plurals')
    for n, raw in en_s.items():
        if not raw.strip(): bad(f'empty English value {n}')
        if not apostrophes_ok(raw): bad(f'unescaped apostrophe in English {n}: {raw[:50]}')

    calls = engine_calls()
    seen = {}
    for f, k, en in calls:
        if k == '?': bad(f'{f}: {en}'); continue
        if k in seen and seen[k] != en: bad(f'engine key {k} used with different defaults')
        seen[k] = en
        if k not in en_s: bad(f'engine key {k} ({f}) has no English resource'); continue
        if android_unescape(en_s[k]) != en: bad(f'engine default differs from resource for {k}:\n   code: {en[:80]!r}\n   xml : {android_unescape(en_s[k])[:80]!r}')
    print(f'Engine: {len(calls)} Tr.t calls, {len(seen)} distinct keys')

    for lang in ([only] if only else LANGS):
        folder = os.path.join(RES, f'values-{lang}')
        if not os.path.isdir(folder): print(f'[{lang}] no folder yet'); continue
        ls, lp, errs = load(folder)
        for e in errs: bad(f'[{lang}] {e}')
        miss = [k for k in en_s if k not in ls]; extra = [k for k in ls if k not in en_s]
        pm = [k for k in en_p if k not in lp]; pe = [k for k in lp if k not in en_p]
        for k in miss[:15]: bad(f'[{lang}] missing {k}')
        if len(miss) > 15: bad(f'[{lang}] ... {len(miss) - 15} more missing strings')
        for k in extra[:10]: bad(f'[{lang}] extra key {k}')
        for k in pm: bad(f'[{lang}] missing plurals {k}')
        for k in pe: bad(f'[{lang}] extra plurals {k}')
        for k, raw in ls.items():
            if k not in en_s: continue
            if not raw.strip(): bad(f'[{lang}] empty {k}')
            if not apostrophes_ok(raw): bad(f'[{lang}] unescaped apostrophe {k}: {raw[:50]}')
            a = sorted(PH.findall(android_unescape(en_s[k]))); b = sorted(PH.findall(android_unescape(raw)))
            if a != b: bad(f'[{lang}] placeholders differ in {k}: en {a} vs {b}')
        for k, items in lp.items():
            if k not in en_p: continue
            if 'other' not in items: bad(f'[{lang}] plurals {k} lacks other')
            for q, raw in items.items():
                if not apostrophes_ok(raw): bad(f'[{lang}] unescaped apostrophe in plural {k}/{q}')
                a = sorted(PH.findall(android_unescape(en_p[k].get('other', '')))); b = sorted(PH.findall(android_unescape(raw)))
                if a != b: bad(f'[{lang}] plural placeholders differ in {k}/{q}: {a} vs {b}')
        print(f'[{lang}] {len(ls)}/{len(en_s)} strings, {len(lp)}/{len(en_p)} plurals')
    print('OK' if not problems else f'{problems} problem(s)')
    sys.exit(1 if problems else 0)

if __name__ == '__main__':
    main()
