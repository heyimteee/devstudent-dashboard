package com.devstudent.feature.focustimeanalysis.model

// ============================================================================
//  MODEL / DATA layer (Tristan)
// ============================================================================
//  Data source for this feature: Local Room database (read-only)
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

/** Single source of data for the Focus Time Analytics feature. */
class FocusTimeAnalysisRepository {
    // TODO(Tristan): implement your data access here.
}
