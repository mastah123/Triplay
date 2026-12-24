package app.triplay.feature.online.data

import android.util.Log
import app.triplay.feature.online.model.OnlineItem
import app.triplay.feature.online.model.OnlineService
import kotlin.coroutines.cancellation.CancellationException

private const val PER_SERVICE = 5

/** Songs by the same artist on the services [item] does not come from. */
internal suspend fun searchOtherServices(item: OnlineItem): List<OnlineItem> {
    val query = item.uploader.ifBlank { item.title }
    return (OnlineService.entries - item.service).flatMap { service ->
        try {
            OnlineSearch.search(
                service,
                query,
            ).items.take(PER_SERVICE).map { it.copy(service = service) }
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Log.w(
                "OtherServices",
                "A service could not be searched",
                exception,
            )
            emptyList()
        }
    }
}
