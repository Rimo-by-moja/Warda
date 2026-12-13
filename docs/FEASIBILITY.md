# Milestone 0: what TikTok's official routes allow

Checked in December 2026 against TikTok's developer documentation. This is an engineering
summary, not legal advice.

## What Warda can use

| Route | What it gives | Needs approval |
|---|---|---|
| [Embed Player](https://developers.tiktok.com/doc/embed-player/) | Playback of a known post ID, with play, pause, seek and mute, and progress events | No registration described |
| [oEmbed](https://developers.tiktok.com/doc/embed-videos) | Embed markup and metadata for a known public URL | No registration described |
| [Display API](https://developers.tiktok.com/docs/en/tiktok-api-scopes) | The signed-in user's own profile and videos | Yes |
| [Data Portability API](https://developers.tiktok.com/products/data-portability-api/) | A user's own data export, **EEA and UK users only** | Yes |
| [Research API](https://developers.tiktok.com/docs/en/about-research-api) | Public videos and comments, **non-profit researchers only** | Yes |

## Where the README and reality disagree

1. **There is no official source of content to recommend.** No scope offers a public feed,
   search, trending posts, or other people's comments or captions to an app like Warda. The
   embed player is a cross-origin frame, so its audio and video cannot be analysed either.
   Warda can only rank posts the user brings to it. This affects Milestone 4 ("content
   discovery") and most of Milestone 5.
2. **The [Developer Terms](https://www.tiktok.com/legal/page/global/tik-tok-developer-terms-of-service/en)
   conflict with the project's design** for anyone who registers for TikTok's APIs. General
   restrictions forbid (p) competing with or replicating TikTok services, with an exception
   for use of the Data Portability API; (h) building profiles or databases about individuals,
   devices, content or browsers; and (e) combining the developer services with open-source
   software in a way that would subject them to its licence, which matters for AGPL-3.0. The
   terms do not say whether using only the public embed player or oEmbed binds you to them.
3. **[App review](https://developers.tiktok.com/docs/en/app-review-guidelines) does not
   approve apps for personal use or still in development.** It requires a finished public
   website with a privacy policy and terms of service, a demo video, and an app name that
   does not refer to TikTok.
4. **Account login needs a server.** The
   [token request](https://developers.tiktok.com/docs/en/oauth-get-a-user-access-token)
   requires a `client_secret`, which cannot ship inside an open-source app. This is at odds
   with "local-first".
5. **Playback is not private from TikTok.** The player is TikTok's own code, loaded from
   TikTok, so TikTok sees the IP address, device details and the post being watched.
6. **oEmbed may not last.** TikTok's page says Embed Videos "will be deprecated soon" and
   recommends the Embed Player. Warda treats oEmbed metadata as optional for this reason.
7. **The age-restriction statement is unverified.** No page checked here says so. Warda
   reports whatever error the player returns.

## Possible directions for Milestone 4

- **Rank what the user brings:** shared links, plus the file from TikTok's "Download your
  data" feature, imported by hand. No API, developer approval or server is needed.
- **Add sources with open APIs** (the README already allows "other compatible content
  sources") if a real discovery feed matters more than it being TikTok.
- **Private endpoints or scraping** are not recommended: the README does not assume access
  to them.

## Not yet verified

These need a real device:

- the embed player playing inside Warda's WebView, and sending its events;
- which oEmbed fields are returned (the documented example has no title or author);
- oEmbed behaviour for photo posts and for private or deleted posts;
- short link redirects.
