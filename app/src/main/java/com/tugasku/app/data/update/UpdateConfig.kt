package com.tugasku.app.data.update

// Satu tempat untuk sumber rilis. Ganti di sini kalau repo pindah.
const val GITHUB_OWNER = "Skyvee-Tech"
const val GITHUB_REPO = "TugasKu-app-manager"
const val UPDATE_API_URL = "https://api.github.com/repos/$GITHUB_OWNER/$GITHUB_REPO/releases/latest"

// Pemeriksaan otomatis maksimal sekali per 24 jam. Pemeriksaan manual selalu jalan.
const val UPDATE_CHECK_INTERVAL_MS = 24L * 60L * 60L * 1000L
internal const val UPDATE_TIMEOUT_MS = 10_000
