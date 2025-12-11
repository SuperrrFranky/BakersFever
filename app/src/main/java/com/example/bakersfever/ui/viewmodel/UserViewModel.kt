package com.example.bakersfever.ui.viewmodel


import android.content.Context
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bakersfever.data.user.PreferencesManager
import com.example.bakersfever.data.user.UserAccount
import com.example.bakersfever.data.user.UserRepository
import com.example.bakersfever.data.voucher.Voucher
import com.example.bakersfever.data.voucher.voucher1
import com.example.bakersfever.data.voucher.voucher2
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class UserViewModel(private val userRepository: UserRepository) : ViewModel() {
    private val _liveUser = MutableStateFlow(UserAccount("", "", "", false, 0, emptyList()))
    private val liveUser: StateFlow<UserAccount> = _liveUser.asStateFlow()
    private var voucher: Voucher = Voucher("", "", 0, 0)
    private val _voucherUiState = MutableStateFlow(VoucherUiState(false))
    private val _voucherClaimedUiState = MutableStateFlow(VoucherClaimedUiState(false))

    val emptyUser = UserAccount("", "", "", false, 0, listOf())

    init {

    }

    fun deleteUser(phone: String) {
        viewModelScope.launch {
            userRepository.deleteUser(phone)
        }
    }

    private fun addUser(user: UserAccount) {
        viewModelScope.launch {
            userRepository.addUser(user)
        }
    }

    fun getUser(phone: String) {
        viewModelScope.launch {
            _liveUser.update {
                userRepository.getUser(phone).filterNotNull().first()
            }
        }
    }

    fun getUserName(): String {
        return _liveUser.value.username
    }

    fun getIsAdmin(): Boolean {
        return _liveUser.value.isAdmin
    }

    fun getPhoneNum(): String {
        return _liveUser.value.phone
    }

    fun setThisVoucher(voucher: Voucher) {
        this.voucher = voucher
    }

    fun getThisVoucher(): Voucher {
        return this.voucher
    }

    fun decreaseUserPoints(points: Int) {
        val newPoint = liveUser.value.point - points
        _liveUser.value.point = newPoint
        viewModelScope.launch {
            userRepository.updateUserPoints(liveUser.value.phone, newPoint)
        }
    }

    fun addUserPoints(points: Int) {
        val newPoint = liveUser.value.point + points
        _liveUser.value.point = newPoint
        viewModelScope.launch {
            userRepository.updateUserPoints(liveUser.value.phone, newPoint)
        }
    }



    fun onClickClaimVoucher(
        context: Context,
        onClickActivity: () -> Unit,
        voucher: Voucher
    ) {
        if (getPoint() >= voucher.point) {
            decreaseUserPoints(voucher.point)
            addUserVoucher(voucher)
            onClickActivity()
        } else
            Toast.makeText(context, "No enough points", Toast.LENGTH_SHORT).show()
    }

    fun deleteVoucher(voucher: Voucher) {
        val currentVoucher = getUserVouchers()
        val updateVoucher = currentVoucher.toMutableList()
        updateVoucher.remove(voucher.id)
        _liveUser.value.voucher = updateVoucher
        viewModelScope.launch {
            userRepository.updateUserVoucher(liveUser.value.phone, updateVoucher)
        }
    }

    fun generateVoucher(id: String): Voucher {
        if (id == "1001") {
            voucher = voucher1
        } else if (id == "1002") {
            voucher = voucher2
        }
        return voucher
    }

    fun addUserVoucher(voucher: Voucher) {
        val currentVouchers = getUserVouchers()
        val updateVouchers = currentVouchers.toMutableList()
        updateVouchers.add(voucher.id)
        liveUser.value.voucher = updateVouchers
        viewModelScope.launch {
            userRepository.updateUserVoucher(_liveUser.value.phone, updateVouchers)
        }
    }

    fun getUserVouchers(): List<String> {
        return _liveUser.value.voucher
    }

    private fun passwordValidate(
        password: String,
        context: Context,
        onLoginClick: () -> Unit,
        preferencesManager: PreferencesManager
    ) {
        if (liveUser.value.password == password) {
            preferencesManager.saveData("phone", liveUser.value.phone)
            preferencesManager.saveData("login", true)
            preferencesManager.saveData("admin",liveUser.value.isAdmin)
            onLoginClick()
        } else {
            Toast.makeText(
                context,
                "Invalid phone number or password",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun loginUser(
        password: String,
        phone: String,
        context: Context,
        onLoginClick: () -> Unit,
        preferencesManager: PreferencesManager
    ) {

        if (phone.isNotEmpty() && password.isNotEmpty()) {
            viewModelScope.launch {
                _liveUser.update {
                    userRepository.loginUser(phone).first()
                }
            }.invokeOnCompletion {
                if (_liveUser.value != null)
                    passwordValidate(password, context, onLoginClick, preferencesManager)
                else
                    Toast.makeText(
                        context,
                        "Invalid phone number or password",
                        Toast.LENGTH_SHORT
                    ).show()
            }

        } else {
            Toast.makeText(context, "All fields are required", Toast.LENGTH_SHORT).show()
        }
    }

    fun logoutUser(onLogout: () -> Unit, preferencesManager: PreferencesManager) {
        preferencesManager.saveData("login", false)
        onLogout()
        _liveUser.update {
            emptyUser
        }
    }

    fun getPoint(): Int {
        return _liveUser.value.point
    }

    fun registerValidate(
        phone: String,
        userName: String,
        password: String,
        onRegisterClick: () -> Unit,
        context: Context,
        preferencesManager: PreferencesManager
    ) {
        if (userName.isNotEmpty() && phone.isNotEmpty() && password.isNotEmpty()) {
            val newUser = UserAccount(
                phone,
                userName,
                password,
                false,
                1000,
                listOf()
            )
            addUser(newUser)
            onRegisterClick()
            getUser(phone)
            preferencesManager.saveData("phone", phone)
            preferencesManager.saveData("login", true)
            preferencesManager.saveData("admin",false)
        } else {
            Toast.makeText(context, "All fields are required", Toast.LENGTH_SHORT).show()
        }
    }

    fun isFromPayment(boolean: Boolean) {
        _voucherUiState.update { state ->
            state.copy(isFromPayment = boolean)
        }
    }

    // Used for Payment Screen (Jy part)
    fun detectNavigate(
        onClickAction: () -> Unit,
        onClickBackPayment: () -> Unit
    ) {
        if (_voucherUiState.value.isFromPayment) {
            onClickBackPayment()
            _voucherClaimedUiState.update { it.copy(isClaimed = true) }
        } else {
            onClickAction()
        }
    }

}

data class VoucherUiState(
    val isFromPayment: Boolean
)

data class VoucherClaimedUiState(
    var isClaimed: Boolean
)
