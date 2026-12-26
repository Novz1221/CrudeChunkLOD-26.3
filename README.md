# CrudeChunkLOD — Minecraft 26.3 Fabric (Android-friendly)

Membuat blok terlihat **jauh lebih burik** — dari voxel downsample 4×4×4 sampai tekstur **1×1 px per wajah blok**. Cocok untuk Android (Mojo / Pojav, OpenGL ES / MobileGlues), murni Java + Mixin, tanpa Distance Horizon / native code.

## Dua lapisan efek

1. **Pixelasi tekstur blok (`pixelateBlocks`, `blockTextureResolution`)**
   - Mengubah langsung data sprite di `TextureAtlas` sebelum mipmap & animasi dibuat, jadi **tetap bekerja dengan Sodium maupun vanilla**.
   - `blockTextureResolution = 1` → setiap wajah blok jadi **1×1 piksel warna rata** (paling burik); `16` = tekstur asli.
   - Berlaku saat resource dimuat: ubah config lalu **F3+T (reload resource)** atau restart game.

2. **Voxel downsample geometri (`voxelSize`, `crudeDurationSeconds`)**
   - Section yang baru load / teleport / pindah dimensi dirender 4×4×4 blok kasar selama beberapa detik, lalu kembali ke mesh full-detail.
   - Meng-hook mesher vanilla (`SectionCompiler` / `RenderSectionRegion`); bila **Sodium aktif**, Sodium mengganti pipeline ini sehingga lapisan geometri tidak aktif — itulah sebabnya efek versi 1.0 terasa "tidak ada" di modpack Sodium. Lapisan pixelasi (no. 1) tetap aktif.

## Konfigurasi — `config/crude_chunks.json`

```json
{
  "enabled": true,
  "crudeDurationSeconds": 3.0,
  "teleportDurationSeconds": 5.0,
  "voxelSize": 4,
  "pixelateBlocks": true,
  "blockTextureResolution": 1,
  "pixelateOnlyBlocks": true
}
```

| Opsi | Default | Fungsi |
|---|---|---|
| `enabled` | `true` | Master switch |
| `crudeDurationSeconds` | `3.0` | Durasi geometri kasar saat chunk baru load (detik) |
| `teleportDurationSeconds` | `5.0` | Durasi lebih panjang setelah teleport / pindah dimensi |
| `voxelSize` | `4` | Ukuran sel voxel (2–8; 4 = 4×4×4 blok) |
| `pixelateBlocks` | `true` | Aktifkan pixelasi tekstur blok (bekerja dengan Sodium) |
| `blockTextureResolution` | `1` | Resolusi tekstur tiap blok: `1` = 1×1 px, `16` = asli |
| `pixelateOnlyBlocks` | `true` | Hanya `block/*` sprites; item/partikel tidak berubah |

## Build

Semua build berjalan di GitHub Actions (JDK 25 + Gradle 9.7.1 + Fabric Loom 1.18.2):

```bash
./gradlew build
```

Hasil: `build/libs/crude_chunks-*.jar`.

## Lisensi

LGPL-3.0 (lihat [LICENSE](LICENSE)).
