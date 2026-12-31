package com.omelan.cofi

import android.content.Intent
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class MainActivityViewModel : ViewModel() {
    private val _pipState = MutableLiveData(false)
    val pipState: LiveData<Boolean> = _pipState

    private val _canGoToPiP = MutableLiveData(false)
    val canGoToPiP: LiveData<Boolean> = _canGoToPiP

    private val _isPiPEnabled = MutableLiveData(false)
    val isPiPEnabled: LiveData<Boolean> = _isPiPEnabled

    private val _intent = MutableLiveData(Intent())
    val intent: LiveData<Intent> = _intent

    fun setIsInPiP(newPiPState: Boolean) {
        _pipState.value = newPiPState
    }

    fun setCanGoToPiP(newCanGoToPiP: Boolean) {
        _canGoToPiP.value = newCanGoToPiP
    }

    fun setIsPiPEnabled(isPiPEnabled: Boolean) {
        _isPiPEnabled.value = isPiPEnabled
    }

    fun setIntent(newIntent: Intent) {
        _intent.value = newIntent
    }
}
