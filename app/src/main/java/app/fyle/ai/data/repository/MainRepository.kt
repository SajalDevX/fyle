package app.fyle.ai.data.repository

/**
 * Placeholder repository contract used to wire Koin providers.
 * Concrete implementations will plug in once the data layer is added.
 */
interface MainRepository {
    fun ping(): String = "pong"
}

class DefaultMainRepository : MainRepository
