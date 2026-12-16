#!/usr/bin/env python3
"""Builds app/src/main/assets/puzzles.tsv from the Lichess puzzle database (CC0).

    curl -O https://database.lichess.org/lichess_db_puzzle.csv.zst
    zstd -dc lichess_db_puzzle.csv.zst | python3 tools/make_puzzles.py > app/src/main/assets/puzzles.tsv

Keeps well-tested puzzles (many plays, small rating deviation, high popularity) for the themes the app teaches,
a few per theme and difficulty level, plus a set of mid-difficulty puzzles flagged for the daily puzzle.
Output lines: id;fen;moves;rating;themes;daily
"""
import csv, random, sys

THEMES = ["mateIn1", "mateIn2", "mateIn3", "backRankMate", "smotheredMate", "fork", "pin", "skewer", "discoveredAttack",
          "doubleCheck", "hangingPiece", "trappedPiece", "deflection", "attraction", "sacrifice", "quietMove",
          "advancedPawn", "endgame"]
PER_BUCKET = 14
POOL_PER_BUCKET = 400     # reservoir size per (theme, level)
DAILY_COUNT = 160
rnd = random.Random(20261216)

def level(r):
    return "easy" if r < 1400 else "medium" if r < 1900 else "hard"

reservoirs = {}   # (theme, level) -> list
seen = {}         # (theme, level) -> count seen
daily_pool, daily_seen = [], 0
rows = {}

reader = csv.reader(sys.stdin)
next(reader)  # header
for row in reader:
    pid, fen, moves, rating, rd, pop, plays, themes = row[:8]
    rating, rd, pop, plays = int(rating), int(rd), int(pop), int(plays)
    if rd > 90 or pop < 90 or plays < 1500:
        continue
    if len(moves.split()) < 2:
        continue
    mine = [t for t in themes.split() if t in THEMES]
    if not mine:
        continue
    rows[pid] = (pid, fen, moves, rating, mine)
    for t in mine:
        key = (t, level(rating))
        seen[key] = seen.get(key, 0) + 1
        bucket = reservoirs.setdefault(key, [])
        if len(bucket) < POOL_PER_BUCKET:
            bucket.append(pid)
        else:
            j = rnd.randrange(seen[key])
            if j < POOL_PER_BUCKET:
                bucket[j] = pid
    if 1100 <= rating <= 1700 and pop >= 95 and plays >= 5000:
        daily_seen += 1
        if len(daily_pool) < 2000:
            daily_pool.append(pid)
        else:
            j = rnd.randrange(daily_seen)
            if j < 2000:
                daily_pool[j] = pid

chosen = {}
for key, pool in sorted(reservoirs.items()):
    pool = pool[:]
    rnd.shuffle(pool)
    for pid in pool[:PER_BUCKET]:
        chosen[pid] = False
rnd.shuffle(daily_pool)
for pid in daily_pool[:DAILY_COUNT]:
    chosen[pid] = True

out = []
for pid in sorted(chosen):
    _, fen, moves, rating, mine = rows[pid]
    out.append(f"{pid};{fen};{moves};{rating};{' '.join(mine)};{1 if chosen[pid] else 0}")
print("# id;fen;moves;rating;themes;daily  (Lichess puzzle database, CC0, https://database.lichess.org/#puzzles)")
print("\n".join(out))
sys.stderr.write(f"{len(out)} puzzles, {sum(chosen.values())} daily\n")
