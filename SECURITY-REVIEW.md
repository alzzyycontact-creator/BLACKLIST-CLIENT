# Security review notes for 2.3.6

This is a limited source review and is **not** a malware-free certification.

* The reported AES/GCM and Windows CryptUnprotectData calls are in the account
  vault implementation: they decrypt the client’s own encrypted vault and its
  system-protected key. The current MicrosoftAccounts backend is disabled and
  does not instantiate the vault. These cryptographic operations were not
  removed or replaced with plaintext: that would weaken account storage.
* The reported Agent-Class string was used to inspect other JAR manifests, not
  to register an agent. The inspection code was disabled already; the unused
  inspection and debugger code has now been removed.
* The previous distribution included encrypted copies of feature classes and a
  dynamic class loader. The matching feature source is also compiled normally
  in the JAR. The encrypted copies and loader have been replaced with a fixed
  allowlist of the compiled implementations. Unknown group names are rejected.
  The old manifest's signature was not verified; it is no longer used.
* The image associates an HTTP body publisher with account protection. The
  protection source contains no HTTP requests; other, separate code does make
  network requests. A static match alone does not prove exfiltration, nor does
  this review prove that no other security issue exists.
* DonutSMP's optional auction feature previously captured API-like keys from
  chat without consent. New captures are now off by default and require the
  Fake Spawner "Capture Donut API Key" setting and a DonutSMP server hostname.
  These conditions also gate use of previously saved keys for requests.
  If enabled, that API key is saved locally in fake-spawner-local.json and sent
  as a bearer token to api.donutsmp.net for price requests. Hostnames alone do
  not authenticate chat messages; enable this only on a server you trust.
* No in-game update downloader/checker is active. Offline account switching is
  distinct from Microsoft sign-in, which remains unavailable in this build.

Do not treat a lower scanner count as proof of safety. Review the source and
scan the exact published JAR independently before using it. Existing API keys
potentially exposed to untrusted servers should be revoked and replaced.

## Offline-only changes in 2.3.7

Microsoft/token account UI, the inactive account vault and the unused license,
credential and hardware-ID implementations have been removed from this build.
Previously saved account/license files are not deleted or migrated. The launcher
account can still be restored; offline names cannot authenticate to online-mode
servers. Remote Blacklist account/cloud authentication is unavailable. The
Blacklist Preset switch was removed; old restore journals are retained for
compatibility and the client attempts to restore prior choices on upgrade.
These changes do not establish that the JAR is malware-free.

## Flagged hat mesh removed in 2.4.3

The reported `emerald_valkyrie.bin` is consumed by the headwear mesh parser as
an HRN1 binary geometry buffer, not by a payload loader. The parser validates
its header, counts, finite coordinates and triangle indices. This observation
does not certify the file or the rest of the client as safe. The Emerald
Valkyrie option, mesh, and texture have been removed from this release rather
than disguising the data to change a scanner result. Other binary model files
remain; whether any scanner will flag them is unknown. Independently scan the
exact new JAR and compare its SHA-256 to the published file.
