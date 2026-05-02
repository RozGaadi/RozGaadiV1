package com.example.myapplication.ui.utils

import android.content.Context

class PreferencesManager(context: Context, private val storage: ICredentialStorage = SharedPrefsCredentialStorage(context)) : ICredentialStorage by storage
