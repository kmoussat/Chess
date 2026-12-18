# Closed test: finding 12 testers (internal notes)

Google requires, for personal developer accounts created after 13 Nov 2023, a closed test with at least 12 testers opted in
for 14 days in a row before production access can be requested. Testers must be real people with real Google accounts.
Do not use fake accounts, bought accounts or "tester farms": Google compares engagement, asks how testers were recruited,
and can refuse access or suspend the developer account.

## Where real testers come from
1. People you know: family, friends, neighbours, colleagues (on a personal Gmail address, not a work account).
   Ask 25 people to get 12 to stay the full 14 days. A 2-minute message works better than a long one.
2. Chess people: local clubs, school or university chess groups, friends who play online.
3. Developer tester-swap communities: you test other developers' closed tests, they test yours (for example the
   subreddit r/AndroidClosedTesting and similar Discord/Telegram groups). Both sides are real people.
4. Your own audience: a short post on the site, social media or a chess forum (check the forum's self-promotion rules).

## What a tester has to do
- Send their Google account email (the one used on their phone's Play Store) so it can be added to the tester list.
- Open the opt-in link on the phone, accept, install the app from Google Play (not the GitHub APK: uninstall that first).
- Keep it installed for 14 days and open it now and then; a few games, one daily puzzle and one lesson is plenty.
- Optional but valuable: send one line of feedback (what was unclear, any crash). Google asks how feedback was collected.

## Setup in Play Console (when the emails are ready)
Testing > Closed testing > Alpha > Testers: create an email list (up to 2,000 addresses), save, then copy the opt-in link.
Alternatively use a Google Group. The link can take a few hours to start working after the release is approved.

## Invitation message (copy, edit, send)
Written for: friends and family who would test the app.

> Hi! I built a chess app (play the computer, lessons, puzzles, themes, no ads) and Google requires 12 people to test it for
> 14 days before I can publish it. Could you help? It takes 2 minutes to set up and then you only need to keep it installed
> and open it a few times.
> 1. Reply with the Gmail address you use on your Android phone.
> 2. I add you to the tester list and send you a link. Open it on your phone and tap "Become a tester".
> 3. Install the app from the Play Store page the link shows, and keep it for 14 days.
> If anything looks wrong or confusing, a one-line reply is perfect. Thank you!

## Tracking
Keep a private list of testers and the date each opted in (no addresses in the repository). Aim for 15 to 20 to leave
room for people who drop out; a tester who opts out before day 14 does not count.

## Short message for WhatsApp or friends (ready to send, 2026-12-18)
> Hi! I made a free chess app and Google needs 12 people to test it for 14 days before it can go public. Could you help? 2 minutes:
> 1. Join this group with your Gmail: https://groups.google.com/g/kxk-chess-testers
> 2. Open this on your Android phone and tap "Become a tester": https://play.google.com/apps/testing/io.github.kxkomega_alt.chess
> 3. Install it from Play and keep it for 14 days, opening it now and then.
> Thank you!

Links: group page and Play opt-in link (both public, no secrets).
