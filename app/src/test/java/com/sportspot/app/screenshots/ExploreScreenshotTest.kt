package com.sportspot.app.screenshots

import android.app.Application
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sportspot.app.core.data.CompanySort
import com.sportspot.app.core.designsystem.components.company.CompanyCard
import com.sportspot.app.core.model.CompanySummary
import com.sportspot.app.core.model.Recommendation
import com.sportspot.app.core.model.RecommendationReason
import com.sportspot.app.core.model.Sport
import com.sportspot.app.feature.explore.components.NearMeChip
import com.sportspot.app.feature.explore.components.SortMenu
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** A recommended venue card with its reason, and the filter row with "near me" on and off. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class)
class ExploreScreenshotTest {

    @Test
    fun recommendedCard() = captureAllVariants("explore_recommended_card") {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            CompanyCard(
                company = sample.copy(recommendation = Recommendation(RecommendationReason.YOUR_SPORT, Sport.PADEL)),
                onClick = {},
                onToggleFavorite = {},
            )
            CompanyCard(
                company = sample.copy(id = "2", name = "Glyfada Padel Club", recommendation = Recommendation(RecommendationReason.PLAYED_HERE)),
                onClick = {},
                onToggleFavorite = {},
            )
        }
    }

    @Test
    fun nearMeFilters() = captureAllVariants("explore_near_me_filters") {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NearMeChip(enabled = false, radiusKm = 10, onEnable = {}, onDisable = {}, onRadiusSelected = {})
                SortMenu(CompanySort.RECOMMENDED, distanceAvailable = false, onSelect = {})
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NearMeChip(enabled = true, radiusKm = 10, onEnable = {}, onDisable = {}, onRadiusSelected = {})
                SortMenu(CompanySort.DISTANCE, distanceAvailable = true, onSelect = {})
            }
        }
    }

    private val sample = CompanySummary(
        id = "1",
        name = "Kifisia Racket Center",
        city = "Athens",
        address = "Kifisias 120",
        ratingAvg = 4.7,
        ratingCount = 128,
        sports = listOf(Sport.PADEL, Sport.TENNIS),
        minPriceCents = 2400,
        currency = "EUR",
        distanceKm = 2.4,
    )
}
