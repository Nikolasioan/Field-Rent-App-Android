package com.sportspot.app.feature.leagues.editor

import com.sportspot.app.core.model.LeagueDetail
import com.sportspot.app.core.model.Sport
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/**
 * Every league option the server understands, with the server's defaults.
 * Only the keys that apply to the chosen sport are sent: the server rejects unknown ones.
 */
data class LeagueSettingsForm(
    // Fixture format (all sports).
    val legs: Int = 1,
    val groups: Int = 2,
    val advancePerGroup: Int = 2,
    // Football.
    val footballWin: Int = 3,
    val footballDraw: Int = 1,
    val footballLoss: Int = 0,
    val yellowCardsForSuspension: Int = 5,
    val redCardSuspensionMatches: Int = 1,
    // Basketball.
    val periods: Int = 4,
    val foulLimit: Int = 5,
    val basketballWin: Int = 2,
    val basketballLoss: Int = 1,
    val basketballForfeit: Int = 0,
    // Volleyball.
    val bestOf: Int = 5,
    val setPoints: Int = 25,
    val decidingSetPoints: Int = 15,
    // Tennis and padel.
    val setsToWin: Int = 2,
    val gamesPerSet: Int = 6,
    val superTiebreak: Boolean = false,
    val racketWin: Int = 1,
    val racketLoss: Int = 0,
) {
    fun toJson(sport: Sport): JsonObject {
        val values = buildMap<String, Any> {
            put("legs", legs)
            put("groups", groups)
            put("advance_per_group", advancePerGroup)
            when (sport) {
                Sport.FOOTBALL -> {
                    put("points_win", footballWin)
                    put("points_draw", footballDraw)
                    put("points_loss", footballLoss)
                    put("yellow_cards_for_suspension", yellowCardsForSuspension)
                    put("red_card_suspension_matches", redCardSuspensionMatches)
                }
                Sport.BASKETBALL -> {
                    put("periods", periods)
                    put("foul_limit", foulLimit)
                    put("points_win", basketballWin)
                    put("points_loss", basketballLoss)
                    put("points_forfeit", basketballForfeit)
                }
                Sport.VOLLEYBALL -> {
                    put("best_of", bestOf)
                    put("set_points", setPoints)
                    put("deciding_set_points", decidingSetPoints)
                }
                Sport.TENNIS, Sport.PADEL -> {
                    put("sets_to_win", setsToWin)
                    put("games_per_set", gamesPerSet)
                    put("final_set", if (superTiebreak) "super_tiebreak" else "normal")
                    put("points_win", racketWin)
                    put("points_loss", racketLoss)
                }
            }
        }
        return JsonObject(
            values.mapValues { (_, v) -> if (v is Int) JsonPrimitive(v) else JsonPrimitive(v.toString()) },
        )
    }

    companion object {
        fun from(league: LeagueDetail): LeagueSettingsForm {
            val d = LeagueSettingsForm()
            fun int(key: String, fallback: Int) = league.setting(key) ?: fallback
            return when (league.sport) {
                Sport.FOOTBALL -> d.copy(
                    footballWin = int("points_win", d.footballWin),
                    footballDraw = int("points_draw", d.footballDraw),
                    footballLoss = int("points_loss", d.footballLoss),
                    yellowCardsForSuspension = int("yellow_cards_for_suspension", d.yellowCardsForSuspension),
                    redCardSuspensionMatches = int("red_card_suspension_matches", d.redCardSuspensionMatches),
                )
                Sport.BASKETBALL -> d.copy(
                    periods = int("periods", d.periods),
                    foulLimit = int("foul_limit", d.foulLimit),
                    basketballWin = int("points_win", d.basketballWin),
                    basketballLoss = int("points_loss", d.basketballLoss),
                    basketballForfeit = int("points_forfeit", d.basketballForfeit),
                )
                Sport.VOLLEYBALL -> d.copy(
                    bestOf = int("best_of", d.bestOf),
                    setPoints = int("set_points", d.setPoints),
                    decidingSetPoints = int("deciding_set_points", d.decidingSetPoints),
                )
                Sport.TENNIS, Sport.PADEL -> d.copy(
                    setsToWin = int("sets_to_win", d.setsToWin),
                    gamesPerSet = int("games_per_set", d.gamesPerSet),
                    superTiebreak = league.settingText("final_set") == "super_tiebreak",
                    racketWin = int("points_win", d.racketWin),
                    racketLoss = int("points_loss", d.racketLoss),
                )
            }.copy(
                legs = int("legs", d.legs),
                groups = int("groups", d.groups),
                advancePerGroup = int("advance_per_group", d.advancePerGroup),
            )
        }
    }
}
