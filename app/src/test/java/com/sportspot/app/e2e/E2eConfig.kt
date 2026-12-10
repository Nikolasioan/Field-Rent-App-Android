package com.sportspot.app.e2e

/**
 * The end-to-end tests drive the real app against a real backend seeded with `python -m scripts.seed`.
 * They only run when `E2E_API_URL` is set (for example `http://localhost:8000/api/v1/`), so the
 * normal unit test run skips them.
 */
object E2eConfig {
    val apiBaseUrl: String = System.getenv("E2E_API_URL")?.trim()?.trimEnd('/')?.plus("/") ?: "http://localhost:8000/api/v1/"
    val enabled: Boolean = !System.getenv("E2E_API_URL").isNullOrBlank()

    const val PLAYER_EMAIL = "player@demo.app"
    const val OWNER_EMAIL = "owner@demo.app"
    const val PASSWORD = "Demo1234"
}
