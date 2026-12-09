package com.sportspot.app.e2e

import com.sportspot.app.R
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

/** Everything a player does, from browsing as a guest to booking, cancelling, leagues and account settings. */
abstract class PlayerJourneys(private val device: E2eDevice) : E2eTest(device) {

    private val venue = "Olympic Arena Marousi"

    @Test
    fun guestBrowsesAndIsAskedToSignInToBook() {
        waitForText(str(R.string.tab_explore))
        scrollListTo(venue)
        waitForText(venue)
        shot("explore")
        click(str(R.string.tab_bookings))
        shot("bookings_guest")
        click(str(R.string.tab_favorites))
        shot("favorites_guest")
        click(str(R.string.tab_profile))
        shot("profile_guest")
        click(str(R.string.tab_explore))
        click(venue)
        waitForText("Pitch A (5x5)", substring = true)
        shot("venue_guest")
        click(str(R.string.action_book))
        shot("book_as_guest")
    }

    @Test
    fun playerBooksAndCancels() {
        signIn(E2eConfig.PLAYER_EMAIL)
        waitForText("Demo Player")
        shot("profile")
        click(str(R.string.tab_explore))
        click(venue)
        waitForText("Pitch A", substring = true)
        shot("venue")
        click(str(R.string.action_book))
        waitForText(str(R.string.slots_pick_day))
        val day = LocalDate.now(ZoneId.of("Europe/Athens")).plusDays(device.dayOffset)
        click(day.dayOfMonth.toString())
        waitForText(str(R.string.slots_timezone_hint, "Europe/Athens"))
        clickDescription("18:00")
        click("2h")
        shot("slot_picker")
        click(str(R.string.action_continue))
        waitForText(str(R.string.checkout_payment_method))
        click(str(R.string.method_on_site))
        type(str(R.string.checkout_notes), "We'll bring our own ball")
        shot("checkout")
        clickButton(str(R.string.checkout_confirm))
        waitForText(str(R.string.booking_success_title))
        shot("booking_confirmed")
        back() // venue
        back() // explore

        click(str(R.string.tab_bookings))
        waitForText(venue, substring = true)
        shot("my_bookings")
        click(venue, substring = true)
        waitForText(str(R.string.booking_cancel))
        shot("booking_detail")
        if (supportsTextDialogs) {
            click(str(R.string.booking_cancel))
            shot("booking_cancel_dialog")
            clickButton(str(R.string.booking_cancel_confirm))
            waitForText(str(R.string.booking_cancelled_message))
            shot("booking_cancelled")
        }
    }

    @Test
    fun playerFollowsLeaguesAndFavorites() {
        signIn(E2eConfig.PLAYER_EMAIL)
        click(str(R.string.tab_explore))
        waitForText("Glyfada Padel Club")
        clickDescription(str(R.string.cd_add_favorite)) // the first venue in the list
        click(str(R.string.tab_favorites))
        waitForText("Glyfada Padel Club")
        shot("favorites")

        click(str(R.string.tab_leagues))
        waitForText("Marousi 5-a-side League")
        shot("leagues")
        click("Marousi 5-a-side League")
        waitForText("Marousi Lions")
        shot("league_table")
        click(str(R.string.league_tab_fixtures))
        shot("league_fixtures")
        click(str(R.string.league_tab_stats))
        shot("league_stats")
        click(str(R.string.league_tab_teams))
        shot("league_teams")
        click("Kifisia Eagles")
        shot("team")
    }

    @Test
    fun playerManagesAccount() {
        signIn(E2eConfig.PLAYER_EMAIL)
        waitForText("Demo Player")
        click(str(R.string.profile_edit))
        shot("edit_profile")
        back()
        click(str(R.string.security_title))
        shot("security")
        back()
        click(str(R.string.profile_language))
        shot("language")
    }
}
