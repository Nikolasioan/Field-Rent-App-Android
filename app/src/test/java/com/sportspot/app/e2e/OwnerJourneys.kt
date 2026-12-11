package com.sportspot.app.e2e

import com.sportspot.app.R
import org.junit.Test

/** Everything a venue owner does: dashboard, bookings calendar, venue, fields and opening hours. */
abstract class OwnerJourneys(device: E2eDevice) : E2eTest(device) {

    private val venue = "Olympic Arena Marousi"

    @Test
    fun ownerRunsTheVenue() {
        signIn(E2eConfig.OWNER_EMAIL)
        waitForText(str(R.string.owner_stat_today))
        shot("dashboard_today")
        click(str(R.string.dashboard_view_insights))
        waitForText(str(R.string.insights_revenue))
        shot("dashboard_insights")
        // Custom keeps this month's dates; the dates box opens the calendar.
        click(str(R.string.insights_period_custom))
        waitForText(str(R.string.insights_compare_custom), substring = true)
        clickDescription(str(R.string.insights_custom_change))
        waitForText(str(R.string.insights_custom_title))
        click(plural(R.plurals.insights_custom_last_days, 90))
        shot("insights_custom_picker")
        click(str(R.string.insights_custom_show))
        scrollListTo(plural(R.plurals.insights_days, 90), substring = true)
        waitForText(str(R.string.insights_compare_custom), substring = true)
        shot("insights_custom")
        scrollListTo(str(R.string.insights_revenue_over_time))
        shot("dashboard_revenue_chart")
        scrollListTo(str(R.string.insights_busy_hours))
        shot("dashboard_busy_hours")
        scrollListTo(str(R.string.insights_reviews))
        shot("dashboard_customers_reviews")
        tab(R.string.tab_bookings)
        shot("bookings_calendar")
        click(str(R.string.owner_new_booking))
        waitForText(str(R.string.new_booking_section_repeat))
        shot("new_booking")
        back()
        tab(R.string.tab_venues)
        waitForText(venue)
        shot("venues")
    }

    @Test
    fun ownerEditsVenueFieldsAndHours() {
        signIn(E2eConfig.OWNER_EMAIL)
        tab(R.string.tab_venues)
        waitForText(venue)
        clickDescription(str(R.string.owner_edit_venue))
        waitForText(str(R.string.owner_section_details))
        shot("venue_editor")
        back()
        click("Pitch A", substring = true)
        waitForText(str(R.string.owner_section_price))
        shot("field_editor")
        back()
        clickDescription(str(R.string.owner_schedule))
        waitForText(str(R.string.schedule_weekly_hours))
        shot("opening_hours")
        click("Off-peak", substring = true)
        shot("rule_editor")
    }
}
