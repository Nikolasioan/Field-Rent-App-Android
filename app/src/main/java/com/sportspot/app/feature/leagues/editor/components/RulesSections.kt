package com.sportspot.app.feature.leagues.editor.components

import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.form.FormSection
import com.sportspot.app.core.designsystem.components.form.SwitchRow
import com.sportspot.app.core.model.LeagueFormat
import com.sportspot.app.core.model.Sport
import com.sportspot.app.core.designsystem.components.stepper.NumberStepper
import com.sportspot.app.feature.leagues.editor.LeagueSettingsForm

private val POINTS = 0..10

/** Fixture shape: home-and-away legs, groups and how many advance. Hidden for formats it doesn't apply to. */
@Composable
fun FixtureFormatSection(
    format: LeagueFormat,
    settings: LeagueSettingsForm,
    locked: Boolean,
    onChange: ((LeagueSettingsForm) -> LeagueSettingsForm) -> Unit,
) {
    if (format == LeagueFormat.KNOCKOUT || format == LeagueFormat.CUSTOM) return
    FormSection(
        title = stringResource(R.string.league_section_fixtures),
        subtitle = stringResource(if (locked) R.string.league_fixtures_locked else R.string.league_section_fixtures_hint),
    ) {
        OptionChips(
            label = stringResource(R.string.league_setting_legs),
            options = listOf(1, 2),
            selected = settings.legs,
            optionLabel = { stringResource(if (it == 1) R.string.league_legs_single else R.string.league_legs_double) },
            onSelect = { v -> onChange { it.copy(legs = v) } },
            enabled = !locked,
        )
        if (format == LeagueFormat.GROUPS_KNOCKOUT) {
            NumberStepper(
                label = stringResource(R.string.league_setting_groups),
                value = settings.groups,
                onValueChange = { v -> onChange { it.copy(groups = v) } },
                range = 2..8,
                enabled = !locked,
            )
            OptionChips(
                label = stringResource(R.string.league_setting_advance),
                supporting = stringResource(R.string.league_setting_advance_hint),
                options = listOf(1, 2, 4),
                selected = settings.advancePerGroup,
                optionLabel = { it.toString() },
                onSelect = { v -> onChange { it.copy(advancePerGroup = v) } },
                enabled = !locked,
            )
        }
    }
}

/** Scoring and standings rules for the league's sport. */
@Composable
fun SportRulesSection(
    sport: Sport,
    settings: LeagueSettingsForm,
    scoringLocked: Boolean,
    onChange: ((LeagueSettingsForm) -> LeagueSettingsForm) -> Unit,
) {
    FormSection(
        title = stringResource(R.string.league_section_rules),
        subtitle = stringResource(if (scoringLocked) R.string.league_rules_locked else R.string.league_section_rules_hint),
    ) {
        when (sport) {
            Sport.FOOTBALL -> FootballRules(settings, onChange)
            Sport.BASKETBALL -> BasketballRules(settings, scoringLocked, onChange)
            Sport.VOLLEYBALL -> VolleyballRules(settings, scoringLocked, onChange)
            Sport.TENNIS, Sport.PADEL -> RacketRules(settings, scoringLocked, onChange)
        }
    }
}

@Composable
private fun FootballRules(s: LeagueSettingsForm, onChange: ((LeagueSettingsForm) -> LeagueSettingsForm) -> Unit) {
    NumberStepper(stringResource(R.string.league_points_win), s.footballWin, { v -> onChange { it.copy(footballWin = v) } }, POINTS)
    NumberStepper(stringResource(R.string.league_points_draw), s.footballDraw, { v -> onChange { it.copy(footballDraw = v) } }, POINTS)
    NumberStepper(stringResource(R.string.league_points_loss), s.footballLoss, { v -> onChange { it.copy(footballLoss = v) } }, POINTS)
    HorizontalDivider()
    NumberStepper(
        label = stringResource(R.string.league_yellow_suspension),
        supporting = stringResource(R.string.league_yellow_suspension_hint),
        value = s.yellowCardsForSuspension,
        valueText = if (s.yellowCardsForSuspension == 0) stringResource(R.string.league_off) else s.yellowCardsForSuspension.toString(),
        onValueChange = { v -> onChange { it.copy(yellowCardsForSuspension = v) } },
        range = 0..20,
    )
    NumberStepper(
        label = stringResource(R.string.league_red_suspension),
        supporting = pluralStringResource(
            R.plurals.league_red_suspension_hint,
            s.redCardSuspensionMatches,
            s.redCardSuspensionMatches,
        ),
        value = s.redCardSuspensionMatches,
        onValueChange = { v -> onChange { it.copy(redCardSuspensionMatches = v) } },
        range = 0..10,
    )
}

@Composable
private fun BasketballRules(
    s: LeagueSettingsForm,
    locked: Boolean,
    onChange: ((LeagueSettingsForm) -> LeagueSettingsForm) -> Unit,
) {
    OptionChips(
        label = stringResource(R.string.league_periods),
        options = listOf(4, 2),
        selected = s.periods,
        optionLabel = { stringResource(if (it == 4) R.string.league_periods_quarters else R.string.league_periods_halves) },
        onSelect = { v -> onChange { it.copy(periods = v) } },
        enabled = !locked,
    )
    OptionChips(
        label = stringResource(R.string.league_foul_limit),
        supporting = stringResource(R.string.league_foul_limit_hint),
        options = listOf(5, 6),
        selected = s.foulLimit,
        optionLabel = { it.toString() },
        onSelect = { v -> onChange { it.copy(foulLimit = v) } },
        enabled = !locked,
    )
    HorizontalDivider()
    NumberStepper(stringResource(R.string.league_points_win), s.basketballWin, { v -> onChange { it.copy(basketballWin = v) } }, POINTS)
    NumberStepper(stringResource(R.string.league_points_loss), s.basketballLoss, { v -> onChange { it.copy(basketballLoss = v) } }, POINTS)
    NumberStepper(
        label = stringResource(R.string.league_points_forfeit),
        supporting = stringResource(R.string.league_points_forfeit_hint),
        value = s.basketballForfeit,
        onValueChange = { v -> onChange { it.copy(basketballForfeit = v) } },
        range = POINTS,
    )
}

@Composable
private fun VolleyballRules(
    s: LeagueSettingsForm,
    locked: Boolean,
    onChange: ((LeagueSettingsForm) -> LeagueSettingsForm) -> Unit,
) {
    OptionChips(
        label = stringResource(R.string.league_best_of),
        options = listOf(5, 3),
        selected = s.bestOf,
        optionLabel = { stringResource(R.string.league_best_of_value, it) },
        onSelect = { v -> onChange { it.copy(bestOf = v) } },
        enabled = !locked,
    )
    NumberStepper(
        label = stringResource(R.string.league_set_points),
        value = s.setPoints,
        onValueChange = { v -> onChange { it.copy(setPoints = v) } },
        range = 15..30,
        enabled = !locked,
    )
    NumberStepper(
        label = stringResource(R.string.league_deciding_set_points),
        value = s.decidingSetPoints,
        onValueChange = { v -> onChange { it.copy(decidingSetPoints = v) } },
        range = 10..30,
        enabled = !locked,
    )
    // Volleyball standings use the FIVB 3-3-2-1-0 table; the hint says so instead of offering settings.
    Text(
        stringResource(R.string.league_volleyball_points_hint),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun RacketRules(
    s: LeagueSettingsForm,
    locked: Boolean,
    onChange: ((LeagueSettingsForm) -> LeagueSettingsForm) -> Unit,
) {
    OptionChips(
        label = stringResource(R.string.league_match_length),
        options = listOf(1, 2, 3),
        selected = s.setsToWin,
        optionLabel = { stringResource(R.string.league_best_of_value, it * 2 - 1) },
        onSelect = { v -> onChange { it.copy(setsToWin = v) } },
        enabled = !locked,
    )
    OptionChips(
        label = stringResource(R.string.league_games_per_set),
        options = listOf(6, 4),
        selected = s.gamesPerSet,
        optionLabel = { stringResource(if (it == 6) R.string.league_games_six else R.string.league_games_four) },
        onSelect = { v -> onChange { it.copy(gamesPerSet = v) } },
        enabled = !locked,
    )
    if (s.setsToWin > 1) {
        SwitchRow(
            title = stringResource(R.string.league_super_tiebreak),
            subtitle = stringResource(R.string.league_super_tiebreak_hint),
            checked = s.superTiebreak,
            onCheckedChange = { v -> onChange { it.copy(superTiebreak = v) } },
            enabled = !locked,
        )
    }
    HorizontalDivider()
    NumberStepper(stringResource(R.string.league_points_win), s.racketWin, { v -> onChange { it.copy(racketWin = v) } }, POINTS)
    NumberStepper(stringResource(R.string.league_points_loss), s.racketLoss, { v -> onChange { it.copy(racketLoss = v) } }, POINTS)
}
