package com.sportspot.app.feature.owner.components

import com.sportspot.app.core.data.OwnerRepository
import com.sportspot.app.core.model.CompanyDetail
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/** The owner's venues and the one currently selected, as observed by every owner tab. */
data class OwnerCompanies(
    val all: List<CompanyDetail>?,
    val selected: CompanyDetail?,
) {
    val loaded: Boolean get() = all != null
    val hasNone: Boolean get() = all?.isEmpty() == true
}

fun OwnerRepository.observeCompanies(): Flow<OwnerCompanies> =
    combine(companies, selectedCompanyId) { all, id -> OwnerCompanies(all, all?.firstOrNull { it.id == id }) }
