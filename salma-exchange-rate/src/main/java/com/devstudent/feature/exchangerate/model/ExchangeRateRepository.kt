package com.devstudent.feature.exchangerate.model

// ============================================================================
//  MODEL / DATA layer (Salma)
// ============================================================================
//  Data source for this feature: Exchange Rate API
//
//  Everything about getting and shaping data lives in model/:
//  - data classes / DTOs for the JSON or DB rows
//  - Retrofit API interface, Room entity/DAO/database, etc.
//  - this repository: the single entry point the ViewModel talks to. It fetches
//    raw data, converts it to clean models, and does it off the main thread
//    (`withContext(Dispatchers.IO) { ... }`).
//
//  Organise sub-packages however you like (e.g. model/remote, model/local).
//  API keys must NOT be hardcoded/committed - see the README.
// ============================================================================

/** Single source of data for the Tech Subscriptions Converter feature. */
class ExchangeRateRepository {
    // TODO(Salma): implement your data access here.
}
