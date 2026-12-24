package id.xypi.data

sealed interface AppLoadState {
    data object Loading : AppLoadState
    data class Loaded(
        val apps: List<AppEntry>,
        val partialFailure: Boolean = false,
    ) : AppLoadState
    data object Failed : AppLoadState
}

internal fun AppLoadState.gated(settingsLoaded: Boolean): AppLoadState =
    if (settingsLoaded) this else AppLoadState.Loading

object AppLoadLogic {
    fun reduce(results: List<Result<List<AppEntry>>>): AppLoadState {
        if (results.isEmpty()) return AppLoadState.Loaded(emptyList())
        val successes = results.mapNotNull { it.getOrNull() }
        if (successes.isEmpty()) return AppLoadState.Failed
        return AppLoadState.Loaded(
            apps = successes.flatten(),
            partialFailure = successes.size < results.size ||
                (results.size > 1 && successes.any { it.isEmpty() }),
        )
    }
}
