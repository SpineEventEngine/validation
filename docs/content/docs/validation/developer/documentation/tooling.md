---
title: External tooling
description: The external tools the documentation build depends on and how they are consumed.
headline: Documentation
---

# External tooling

The documentation build leans on three external pieces of tooling: the
[`site-commons`][site-commons] Hugo theme, the [`embed-code-go`][embed-code-go]
tool, and the Hugo + Node toolchain that drives the static-site build. This
page documents what each is, how it is wired into the build, and where it is
pinned. The step-by-step recipes for updating each live in
"[Procedures](procedures.md)".

## `site-commons`

[`site-commons`][site-commons] is the shared Hugo theme and layout library
used by the documentation sites of Spine projects. It provides the
navigation chrome, the sidenav rendering that consumes the
[`sidenav.yml`][sidenav-yml] files, code-highlighting partials, and other
Hugo components that are common across Spine sites.

It is consumed as a Hugo module. Two files wire it in:

- `docs/_preview/hugo.toml` imports `site-commons` and the local `../..`
  module (the `docs/` directory itself) under `[module] [[module.imports]]`:

  ```toml
  [module]
    [[module.imports]]
      path = '../..'
    [[module.imports]]
      path = 'github.com/SpineEventEngine/site-commons'
  ```

  Hugo modules sit on top of a Go module, so this import is resolved through
  `_preview/go.mod`.

- `docs/_preview/go.mod` pins the exact `site-commons` version, expressed as
  a pseudo-version timestamp:

  ```text
  require (
      github.com/SpineEventEngine/site-commons v0.0.0-20261223181145-d489ffc91bf2 // indirect
      github.com/gohugoio/hugo-mod-bootstrap-scss/v5 v5.20300.20800 // indirect
  )
  ```

The `hugo-mod-bootstrap-scss` dependency is a transitive Hugo module pulled
in by `site-commons`; it is listed here because Hugo resolves the full
module graph through this `go.mod`.

The repository-root `docs/go.mod` is a separate file for tooling that
inspects the `docs/` directory as a Go module on its own. The
*authoritative* pin for what gets rendered locally is the one in
`_preview/go.mod`.

### Updating `site-commons`

The procedure is the one documented under "[Theme updates][theme-updates]"
in the `site-commons` README. From `docs/_preview/`, run:

```bash
hugo mod get -u github.com/SpineEventEngine/site-commons
hugo mod npm pack
npm install
```

The last two commands bring the [Node packages](#hugo-and-the-node-toolchain)
declared by the theme. Then commit and push the resulting changes to `go.mod`,
`go.sum`, `package.json`, `package-lock.json`, and `packages/hugoautogen`. The
companion "Updating `site-commons`" recipe in
"[Procedures](procedures.md)" wraps this command with the surrounding
verification steps (preview, sanity check).

## `embed-code-go`

[`embed-code-go`][embed-code-go] is the command-line tool that powers
`:docs:embedCode` and `:docs:checkSamples`. It reads the
`<embed-code>` elements described in "[Embedded examples](embedded-examples.md)",
resolves each `file` reference against the source roots in
[`_settings/embed-code.yml`][embed-code-yml], and either rewrites the
fenced code block beneath the element (`-mode="embed"`) or fails non-zero
on drift (`-mode="check"`).

The tool is consumed as **prebuilt binaries checked into the repository**,
not as a Go module or downloaded artifact. The binaries live under
`docs/_bin/`:

| File                       | When it is used                                          |
|----------------------------|----------------------------------------------------------|
| `embed-code-linux`         | `_script/check-samples` when `GITHUB_ACTIONS=true` (CI). |
| `embed-code-macos`         | Both scripts on Apple silicon (arm64) Macs.              |
| `embed-code-macos-x86_64`  | Both scripts on Intel Macs.                              |
| `embed-code-windows.exe`   | Currently not selected by either script.                 |

Outside CI, `_script/check-samples` and `_script/embed-code` pick the macOS
binary by the host architecture reported by `uname -m`.

There is no version string recorded in this repository; the tool prints
its version when it starts (for example, `Running embed-code v1.2.5.`). The
documentation build does *not* compile the tool. Updating to a new
release means downloading the corresponding assets from the upstream
[releases][embed-code-releases] and replacing the files under `docs/_bin/`.
The step-by-step recipe is "Updating `embed-code-go`" in
"[Procedures](procedures.md)".

## Hugo and the Node toolchain

The `:docs:installDependencies` task runs `npm install` inside `_preview/`
to install the Node packages that Hugo's asset pipeline consumes. They power
the PostCSS processing chain that Hugo invokes for CSS assets: adding vendor
prefixes and discarding comments.

The packages are declared by `site-commons` in its
[`package.hugo.json`][package-hugo-json]. The `hugo mod npm pack` command copies
the declarations to `docs/_preview/packages/hugoautogen/package.json`, which
`docs/_preview/package.json` includes as an npm workspace. Do not edit
the generated files, and do not list the same packages in
`docs/_preview/package.json`: its own entries take precedence over the theme's.
`package-lock.json` is committed and is the authoritative pin.

Hugo itself is *not* installed by the build — the `_script/hugo-serve` and
`_script/hugo-build` scripts assume that `hugo` is on the `PATH`. Install it
from the [Hugo project][hugo-install] before running `:docs:runSite` or
`:docs:buildSite` for the first time. The version is not pinned in this
repository; use a recent extended release that matches what `site-commons`
expects.

## What's next

- "[Procedures](procedures.md)" — the recipes for updating `site-commons`
  and `embed-code-go`, plus the local build and preview commands that use
  the Hugo and Node toolchain described above.

[site-commons]: https://github.com/SpineEventEngine/site-commons
[theme-updates]: https://github.com/SpineEventEngine/site-commons#theme-updates
[package-hugo-json]: https://github.com/SpineEventEngine/site-commons/blob/master/package.hugo.json
[sidenav-yml]: https://github.com/SpineEventEngine/validation-compiler/blob/master/docs/data/docs/validation/2-0-0-snapshot/sidenav.yml
[embed-code-yml]: https://github.com/SpineEventEngine/validation-compiler/blob/master/docs/_settings/embed-code.yml
[embed-code-go]: https://github.com/SpineEventEngine/embed-code-go
[embed-code-releases]: https://github.com/SpineEventEngine/embed-code-go/releases
[hugo-install]: https://gohugo.io/installation/
