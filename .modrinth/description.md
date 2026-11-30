# Slimefun 6 — DrakesCraft Core

**A maintained Slimefun core for Minecraft 1.21 → 26.2, built to run with the largest community addon collection we could load together.**

![Minecraft 1.21 → 26.2](https://img.shields.io/badge/Minecraft-1.21%20%E2%86%92%2026.2-22c55e?style=for-the-badge) ![Java 21+](https://img.shields.io/badge/Java-21%2B-f59e0b?style=for-the-badge) ![License GPL-3.0](https://img.shields.io/badge/License-GPL--3.0-blue?style=for-the-badge)

---

## 🎮 Play it live

This core runs in production on DrakesCraft Season 2 together with **110 Slimefun addons** and 9 consolidated StarSuites.

- **Server IP:** `mc.drakescraft.cl` *(Java & Bedrock, port `25565`)*
- **Website & guide:** [web.drakescraft.cl](https://web.drakescraft.cl)
- **Community:** join our Discord from the links on this page.

---

## ✨ What it is

Slimefun 6 is our continuation of Slimefun 4. The original team ended upstream development with Slimefun 1.21 and invited the community to carry it on in its own fork. This is ours, with thanks to TheBusyBiscuit, Walshy and every contributor who built it.

It owns the base layer of Slimefun: recipes, categories, the guide, research, block storage, cargo networks, energy networks and addon loading. Addons load through the public Slimefun API, and the core never silently rewrites addon data or recipes.

## 🚀 Highlights

### 🌐 One jar from 1.21 to 26.2
- The Universal 26.x line is one code base that loads on Minecraft **1.21** up to **26.2**.
- Production runs on Purpur 26.2 with Java 25.

### 💾 Opt-in storage backends
- `storage.backend`: `file` (default, disk with fsync), `sqlite`, `mysql` or `postgres`.
- SQL backends write asynchronously and flush everything on shutdown.
- The first SQL start imports your disk data without touching the files. If SQL fails, the core falls back to disk.

### ⚡ Hybrid native acceleration
- Optional Rust libraries speed up deterministic work such as EnergyNet aggregation.
- Java stays authoritative for Bukkit state. A missing or failing native library falls back to Java automatically.
- `/sf native` reports native calls, fallbacks and failures.

### 🛠️ New commands
- `/sf tick` — freeze ticking.
- `/sf storage [status|export]` — storage status and export.
- `/sf balance [addon]`, `/sf itemid`, `/sf addons` — balance data, item IDs, and versions and item count per addon.

### 🛡️ Controlled SFMaster guide delivery
- One authority checks both category pages and search results.
- Players with `odysseia.sfmaster.active` receive one item per claim, on a rolling quota that survives restarts.
- Addons are default-deny: only configured addons or exact item IDs are eligible.

### 🧩 Fixes ported from the community
Cargo frequency parsing, piglin bartering bias, backpack hand-swap, vein-mining pickaxe on Slimefun blocks, and research stats without enabled items. Each fix comes from another GPL-3 Slimefun fork or an unmerged upstream PR and is covered by tests.

---

## 📋 Requirements

| | |
|---|---|
| **Minecraft** | 1.21 → 26.2 |
| **Server** | Paper or Purpur |
| **Java** | 21 or newer (production: Java 25) |

Versions older than 1.21 are not supported.

## 📦 Installation & updates

1. Back up your current Slimefun jar and storage.
2. Keep **exactly one** Slimefun core jar in `plugins/`.
3. Never hot-reload Slimefun or replace its jar while the server is running.
4. Restart during a maintenance window. Check the startup log, the addon load list, BlockStorage loading and that there is no duplicate-plugin warning.
5. Smoke-test the Slimefun Guide, a machine, a CargoNet operation and an EnergyNet operation.

> An addon that runs on our server is not a stability guarantee. Each addon has its own authors, source and license. Test it before production use.

---

## 🐞 Support

Found a bug? Open a ticket on the **Issues** link of this page and attach the generated error report there.

> Do not post error reports on public paste services: they can contain server paths, plugin lists and other operational metadata.

## 📄 License & credits

- Maintained by **JackStar** under **DrakesCraft Labs**.
- Based on Slimefun 4 by its upstream authors and the open-source community, with fixes from SlimefunGuguProject/Slimefun4, Slimefun5 and Slimefun-United.
- Independent community project, not affiliated with or endorsed by the original Slimefun team.
- Distributed under the **GNU General Public License v3.0**.
