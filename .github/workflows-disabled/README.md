# Upstream workflows, disabled in the ARC fork

GitHub Actions only runs files under `.github/workflows/`. These upstream workflows were moved here so they never run
in the fork (audit H3): `release.yml` handed the signing key to the same Gradle run that resolves unverified artifacts,
`build.yml` restores a Gradle cache without re-checking it, `pages.yml` publishes the pairing page, and `sign-test.yml`
uses a SignPath token. Builds happen in the hermetic container described in the ARC audit; signing is a separate,
offline step. See `NOTICE-ARC.md`.
