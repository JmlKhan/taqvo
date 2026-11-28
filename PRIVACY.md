# Tazkir privacy policy

_Last updated 28 November 2026. Applies to Tazkir 1.0.0 and later on Android and iOS._

Tazkir is a free Islamic app with no account, no ads and no analytics. It works offline.
It uses the internet for two things: sending crash reports when something goes wrong, and
downloading Quran recitations when you ask it to.

## What stays on your phone

Everything the app knows is stored on your device and nowhere else:

- your location, or the city you chose, used to compute prayer times and the Qibla;
- your settings: prayer timetable, notification choices, adhan voice, theme, reciter;
- your Quran bookmarks and reading position;
- your Tasbeeh counts;
- any recitations you have downloaded.

None of this is sent to us or to anyone. There is no server behind Tazkir and no account to
create. Deleting the app deletes all of it.

## Crash reports

This section applies to the iPhone app only. The Android app sends no crash reports.

Tazkir uses Firebase Crashlytics, a Google service, to find and fix crashes. When the app
crashes, a report is sent to Google automatically, usually the next time you open the app. It
contains the error and where in the code it happened, the app version, your phone model and
operating system, the phone's state at the time (such as free memory and storage, battery and
screen orientation), the time, and a random identifier for this installation of the app. Like
any internet request, it also shows Google your IP address. It does not contain your location,
settings, bookmarks or counts, and there is no account or name to attach it to.

We use these reports only to fix the app. Google processes them for us and keeps them for 90
days. How Firebase handles data is described at firebase.google.com/support/privacy.

The app also saves a short report of its latest crash on your phone, which you can email to us
if you choose.

## Location

The app asks for your location only to compute prayer times and the Qibla direction, and
only if you allow it. Picking a city from the built-in list works just as well and needs no
permission. Your location is used on the device and never transmitted.

## Recitation downloads

Recitations are fetched one surah at a time from Tazkir's public data repository on GitHub
(github.com/MohamedAbulgasem/Taqwa-data), and only when you tap Download, tap Play on a
surah you have not downloaded, or choose "Download the whole Quran". By default this
happens over Wi-Fi only; you can allow mobile data in Settings › Quran › Recitation.

Like any download, the request shows GitHub your IP address and which file you asked for,
which reveals the reciter and surah. It carries nothing that identifies you: no account, no
device identifier, no cookie. GitHub's own privacy statement covers what GitHub keeps about
such requests: docs.github.com/site-policy/privacy-policies/github-general-privacy-statement.

Once you have opened anything to do with recitation, whether the reciter list, the Recitation settings or a download, the app also checks once a day for an updated list of reciters, from the same repository. That request is the same for everyone and reveals nothing but your IP address. Until you first use recitation, the app makes no network request for it.

Downloaded recitations can be deleted per reciter in Settings › Quran › Recitation ›
Downloads.

## Read-aloud

If you choose to have the translation or tafsir read aloud after each ayah, your phone's own
text-to-speech voice reads it: one of Apple's voices on iPhone; on Android, a voice from the
phone's speech engine, a separate app (usually Google's or Samsung's) with its own settings and
privacy terms. Tazkir picks only voices that work offline and sends the text nowhere itself. If
an Android phone lacks the voice, "Get the voice" opens the speech engine's own download for it;
on iPhone, voices are added in the Settings app.

## Backups

Tazkir opts out of Android's app backup, so your location and settings are not copied to
Google. On iOS, your settings, bookmarks, counts and downloaded recitations are excluded
from iCloud backup; the only things of Tazkir's that are backed up are the widgets' small caches,
the upcoming prayer times and the hundred ayahs the daily-ayah widget rotates through, neither of
which contains your location, and that backup is encrypted by Apple and never visible to us.

## What Tazkir never does

- No account, sign-in or profile.
- No ads and no advertising identifier.
- No analytics or usage statistics.
- No third-party SDK that talks to the internet, apart from Firebase Crashlytics.
- No sale of data, and no sharing beyond Google processing crash reports for us.

Your phone may send crash reports to Google or Apple under its own settings; those come from
the phone, not from Tazkir, and contain nothing of yours beyond the technical details of the
crash.

## Children

The only data Tazkir collects, from anyone of any age, is the crash reports described above.

## Changes

If a future version needs the network for anything new, this page will say so before that
version ships, with the date above updated.

## Contact

Email jmlkhon17@gmail.com.
