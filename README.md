# Populi

Forge mod: richer villagers / villages (**early development**).

- **Planning docs:** [`docs/`](docs/README.md)
- **Phase A:** bootstrap only — config, optional-mod probe, empty villager capability. No gameplay yet.
- **Multi-version MDK layout:** `1.18.2/`, `1.19.2/`, `1.20.1/`, `1.21.1/` — Java lives under `src/main/java/com/androiddoctorr/populi/`.

Develop mostly in one folder (e.g. `1.20.1`), then sync sources to other Minecraft lines.

```bash
cd 1.20.1
.\gradlew.bat compileJava runClient
```

Quick debug (cheats/op): **`/populi coexistence`** — see [`docs/testing-coexistence.md`](docs/testing-coexistence.md) for log flags (`populi-common.toml` / `populi-server.toml`).

License: MIT (see [`LICENSE`](LICENSE)).
