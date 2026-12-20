# PMNTT (JJK — Sukuna)

A **Jujutsu Kaisen** themed plugin (**Phục Ma Ngự Trù Tử** / Malevolent Shrine) for Minecraft **Folia 1.21.11** (Java 21) integrating **WorldEdit / FAWE**.

## Features

- **Domain Expansion**: Constructs the shrine via `TempleBuilder` using WorldEdit / FAWE API `7.3.6`.
- **Temple Protection**: Guards active domain structures via `TempleProtection`.
- **Combat Skills**: **Cleave**, **Dismantle**, **SureHit** domain strikes, and **AlternateForm**.
- **GUI Menu**: Interactive `PMNTTMenu` and `MenuListener`.
- **Folia-Safe**: Built against Folia API 1.21.11 (`folia-supported: true`).

## Commands & Permissions

| Command | Description | Permission |
| --- | --- | --- |
| `/pmntt [form2\|sure\|stop\|clear]` | Main PMNTT command | `pmntt.use` (default: `op`) |

## Requirements & Build

- **Java 21**
- **Maven**
- **WorldEdit** or **FastAsyncWorldEdit (FAWE)** installed at runtime

```bash
mvn clean package
```

Drop the generated JAR from `target/` into your Folia `plugins/` folder.

## License

Released under the [MIT License](LICENSE).
