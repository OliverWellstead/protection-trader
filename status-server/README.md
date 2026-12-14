# Status file for ProtectionTrader

The deploy folder is `status-server/public`. It has 3 small files and no build step:

| File | Size | Use |
| --- | --- | --- |
| `status.json` | under 100 bytes | The status the plugin reads. Edit this to turn the plugin on or off. |
| `index.html` | about 2 KB | Read-only page that shows the current state. |
| `_headers` | about 100 bytes | Stops Cloudflare and browsers from caching the status file. |

Upload **only the `public` folder**. Do not upload the project folder: the plugin source, the test server and `libs/` are not part of the site, and a folder with a `node_modules` inside can have thousands of files.

## Upload from the Cloudflare dashboard

1. Open dashboard -> Workers and Pages -> Create -> Pages -> Upload assets.
2. Give the project a name, for example `pluginstat`.
3. Drag the `public` folder in, or select the 3 files inside it.
4. Deploy.
5. Open the project -> Custom domains -> Set up a custom domain -> `pluginstat.oliverwellstead.com`. The zone `oliverwellstead.com` must be in the same account. Cloudflare makes the DNS record and the certificate.
6. Test it: open `https://pluginstat.oliverwellstead.com/status.json` in a browser.

For a later change, use "Create new deployment" on the project and upload the folder again.

## Upload with the command line

No install is needed; `npx` runs Wrangler for the upload:

```bash
cd status-server
npx wrangler pages deploy public --project-name=pluginstat
```

## Turn the plugin off and on

Edit `public/status.json`:

* off: `{"enabled": false}`
* on: `{"enabled": true}`

On GitHub you can change it in the browser: open `status.json`, click the pencil, change `true` to `false`, commit. If the project is connected to the repository, Pages puts it live in a few seconds. With a dashboard upload, upload the folder again.

The server picks the change up at its next check: 30 seconds by default, set by `status.check-interval-seconds`. The console prints a warning when the state changes.

The `updatedAt` field is optional. The plugin ignores it; the page shows it.

## Check the site locally

```bash
python3 -m http.server -d status-server/public 8080
```

Then open `http://127.0.0.1:8080/`. A plain file server ignores `_headers`; Cloudflare Pages uses it.

## Cost

Pages is free for this use. The plugin makes 2 requests a minute at most.
