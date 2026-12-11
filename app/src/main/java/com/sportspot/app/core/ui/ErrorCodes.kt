package com.sportspot.app.core.ui

import androidx.annotation.StringRes
import com.sportspot.app.R

/**
 * Translated messages for the API's stable error codes. The server's own message is English only,
 * so every code a user can run into is listed here. Codes whose server message depends on the
 * situation (limits, formats) fall back to that message.
 */
@StringRes
fun messageForErrorCode(code: String): Int? = when (code) {
    "email_not_verified" -> R.string.error_email_not_verified
    "email_taken" -> R.string.validation_email_taken
    "invalid_credentials" -> R.string.error_wrong_password
    "account_inactive" -> R.string.error_account_inactive
    "account_exists" -> R.string.error_account_exists
    "provider_email_missing" -> R.string.error_provider_email_missing
    "invalid_provider_token" -> R.string.error_provider_token
    "provider_not_configured" -> R.string.error_provider_not_configured
    "provider_unavailable" -> R.string.error_provider_unavailable
    "identity_in_use" -> R.string.error_identity_in_use
    "provider_already_linked" -> R.string.error_provider_already_linked
    "identity_not_found" -> R.string.error_identity_not_found
    "last_sign_in_method" -> R.string.error_last_sign_in_method
    "sign_in_conflict" -> R.string.error_sign_in_conflict
    "invalid_code" -> R.string.verify_invalid_code
    "code_required" -> R.string.error_code_required
    "same_email" -> R.string.validation_email_same
    "same_password" -> R.string.error_same_password
    "terms_not_accepted" -> R.string.error_terms_not_accepted
    "rate_limited" -> R.string.error_rate_limited
    "has_upcoming_bookings" -> R.string.error_has_upcoming_bookings
    "has_companies" -> R.string.error_has_companies
    "session_not_found" -> R.string.error_session_not_found
    "validation_error" -> R.string.error_validation
    "integrity_failed" -> R.string.error_integrity_failed
    "follow_limit" -> R.string.error_follow_limit
    "requests_closed" -> R.string.error_requests_closed
    "request_pending" -> R.string.error_request_pending
    "already_in_league" -> R.string.error_already_in_league
    "request_answered" -> R.string.error_request_answered
    "request_limit" -> R.string.error_request_limit
    "team_exists" -> R.string.error_team_exists
    "team_limit" -> R.string.error_team_limit
    "already_member" -> R.string.error_already_member
    "invite_self" -> R.string.error_invite_self
    "invite_limit" -> R.string.error_invite_limit
    "league_public" -> R.string.error_league_public
    "member_limit" -> R.string.error_member_limit
    "invalid_invite_code" -> R.string.error_invalid_invite_code
    "main_coordinator_only" -> R.string.error_main_coordinator_only
    "cannot_change_main" -> R.string.error_cannot_change_main
    "last_main_coordinator" -> R.string.error_last_main_coordinator
    "not_a_step_down" -> R.string.error_not_a_step_down
    // Promotions
    "code_invalid" -> R.string.error_code_invalid
    "code_not_started" -> R.string.error_code_not_started
    "code_expired" -> R.string.error_code_expired
    "code_paused" -> R.string.error_code_paused
    "code_used_up" -> R.string.error_code_used_up
    "code_already_used" -> R.string.error_code_already_used
    "code_new_customers_only" -> R.string.error_code_new_customers_only
    "code_not_valid_here" -> R.string.error_code_not_valid_here
    "code_min_minutes" -> R.string.error_code_min_minutes
    "code_taken" -> R.string.error_code_taken
    "code_in_use" -> R.string.error_code_in_use
    "promotion_used" -> R.string.error_promotion_used
    "promotion_ended" -> R.string.error_promotion_ended
    "invalid_fields" -> R.string.error_invalid_fields
    "date_in_past" -> R.string.error_date_in_past
    // Bookings, venues and leagues
    "slot_taken" -> R.string.error_slot_taken
    "slot_in_past" -> R.string.error_slot_in_past
    "slot_not_offered" -> R.string.error_slot_not_offered
    "date_out_of_range" -> R.string.error_date_out_of_range
    "too_many_pending_payments" -> R.string.error_too_many_pending_payments
    "cancellation_window_passed" -> R.string.error_cancellation_window_passed
    "payment_method_unavailable" -> R.string.error_payment_method_unavailable
    "own_company" -> R.string.error_own_company
    "not_cancellable" -> R.string.error_not_cancellable
    "payment_not_pending" -> R.string.error_payment_not_pending
    "payment_provider_error" -> R.string.error_payment_provider
    "payments_disabled" -> R.string.error_payments_disabled
    "retry" -> R.string.error_retry
    "review_requires_booking" -> R.string.error_review_requires_booking
    "already_paid" -> R.string.error_already_paid
    "app_booking" -> R.string.error_app_booking
    "not_confirmed" -> R.string.error_not_confirmed
    "online_payment" -> R.string.error_online_payment
    "not_started" -> R.string.error_not_started
    "series_unavailable" -> R.string.error_series_unavailable
    "rule_overlap" -> R.string.error_rule_overlap
    "exception_overlap" -> R.string.error_exception_overlap
    "invalid_image" -> R.string.error_invalid_image
    "image_too_large" -> R.string.error_image_too_large
    "no_payment_method" -> R.string.error_no_payment_method
    "invalid_location" -> R.string.error_invalid_location
    "invalid_input" -> R.string.error_invalid_input
    "invalid_range" -> R.string.error_invalid_range
    "required_field" -> R.string.error_required_field
    "kind_change" -> R.string.error_kind_change
    "schedule_exists" -> R.string.error_schedule_exists
    "settings_locked" -> R.string.error_settings_locked
    "below_team_count" -> R.string.error_below_team_count
    "league_limit" -> R.string.error_league_limit
    "player_limit" -> R.string.error_player_limit
    "number_taken" -> R.string.error_number_taken
    "player_has_records" -> R.string.error_player_has_records
    "teams_unknown" -> R.string.error_teams_unknown
    "match_cancelled" -> R.string.error_match_cancelled
    "bracket_locked" -> R.string.error_bracket_locked
    "no_result" -> R.string.error_no_result
    "results_exist" -> R.string.error_results_exist
    "not_enough_teams" -> R.string.error_not_enough_teams
    "match_limit" -> R.string.error_match_limit
    "applicant_gone" -> R.string.error_applicant_gone
    "organizer" -> R.string.error_organizer
    "knockout_started" -> R.string.error_knockout_started
    "groups_unfinished" -> R.string.error_groups_unfinished
    "knockout_needs_winner" -> R.string.error_knockout_needs_winner
    "custom_format" -> R.string.error_custom_format
    else -> null
}
