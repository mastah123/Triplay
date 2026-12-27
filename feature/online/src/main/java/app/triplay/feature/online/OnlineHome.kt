package app.triplay.feature.online

import app.triplay.feature.online.data.HomeFeedController

/** Call when the user leaves the app, so Home shows something new on return. */
fun refreshOnlineHomeOnReturn() = HomeFeedController.markStale()
