package com.sportspot.app.e2e

/**
 * Screens the walkthroughs run on. The Robolectric qualifiers live on each test class's `@Config`
 * (annotations need constants); this carries what the journeys need to know at run time.
 *
 * [textDialogs] is false where Robolectric never settles once an AlertDialog with a text field is
 * open (a Robolectric window-sizing quirk on 360–599dp wide screens, not an app bug): those steps
 * are checked on the small phone and the tablet instead.
 */
enum class E2eDevice(val folder: String, val textDialogs: Boolean, val dayOffset: Long) {
    SMALL_PHONE("small_phone", textDialogs = true, dayOffset = 1),
    PHONE("phone", textDialogs = false, dayOffset = 2),
    PHONE_DARK_GREEK("phone_dark_greek", textDialogs = false, dayOffset = 3),
    FOLDABLE("foldable", textDialogs = true, dayOffset = 4),
    TABLET("tablet", textDialogs = true, dayOffset = 5),
}
