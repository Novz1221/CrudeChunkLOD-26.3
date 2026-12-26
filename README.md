# CrudeChunkLOD — Minecraft 26.3 Fabric (Android-friendly)

Saat chunk baru load / teleport / pindah dimensi, section langsung dirender sebagai **voxel downsample 4×4×4 bertekstur vanilla** ("burik", blok besar kotak-kotak), lalu otomatis kembali ke mesh full-detail setelah beberapa detik.

Tidak memakai Distance Horizon, tidak ada native library, dan tidak memakai API Sodium/Iris — murni Java + Fabric Mixin, jadi kompatibel dengan Android (Mojo / PojavLauncher, OpenGL ES).

## Cara kerja

- `RenderSectionLifecycleMixin`: menandai setiap `RenderSection` yang baru diberi `sectionNode` (chunk load, perluasan view distance, teleport, pindah dimensi) dengan waktu kedaluwarsa.
- `SectionCompileTaskMixin`: mengaktifkan mode downsample hanya pada thread kompilasi section yang masih dalam jendela "burik".
- `RenderSectionRegionMixin`: membaca blok per sel 4×4×4 (blok non-air paling atas sebagai wakil), sehingga **vanilla `SectionCompiler`, `ModelBlockRenderer`, `FluidRenderer`, dan texture atlas** yang membuat mesh-nya — tekstur blok asli tetap dipakai, tanpa shader/GL kustom.
- `LevelRendererLodMixin`: saat waktu habis, memasukkan `SectionUpdateRenderState` baru dengan `RenderSectionRegion` segar agar vanilla mengompilasi ulang mesh full-detail.

## Konfigurasi

File `config/crude_chunks.json` (dibuat otomatis):

```json
{
  "enabled": true,
  "crudeDurationSeconds": 3.0,
  "teleportDurationSeconds": 5.0,
  "voxelSize": 4
}
```

- `crudeDurationSeconds`: lama chunk baru tampil kasar (detik).
- `teleportDurationSeconds`: lama tambahan saat teleport / pindah dimensi.
- `voxelSize`: ukuran sel voxel (2–8, default 4 = 4×4×4 blok per kubus kasar).

## Build

Semua build dijalankan di GitHub Actions (JDK 25 + Gradle 9.7.1 + Fabric Loom 1.18.2):

```bash
./gradlew build
```

Hasil: `build/libs/crude_chunks-*.jar`.

## Catatan

Ini adalah mod independen baru, bukan port dari mod lain. Lisensi: LGPL-3.0 (lihat [LICENSE](LICENSE)).
