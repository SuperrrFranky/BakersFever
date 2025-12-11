package com.example.bakersfever.ui.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.bakersfever.BakersFeverApplication
import com.example.bakersfever.ui.admin.AdminEditorViewModel
import com.example.bakersfever.ui.admin.ProductEntryViewModel

/**
 * Provides Factory to create instance of ViewModel for the entire app
 */
object AppViewModelProvider {
    val Factory = viewModelFactory {
        // Initializer for ItemEntryViewModel
        initializer {
            ProductEntryViewModel(
                bakersFeverApplication().container.productRepository
            )
        }

        initializer {
            OrderViewModel(
                bakersFeverApplication().container.orderRepository
            )
        }

        initializer {
            UserViewModel(
                bakersFeverApplication().container.userRepository
            )
        }
        // Initializer for HomeViewModel
        initializer {
            AdminEditorViewModel(
                bakersFeverApplication().container.productRepository,
                )
        }
        initializer {
            CartAndPaymentViewModel(
                bakersFeverApplication().container.cartRepository,
            )
        }

        initializer {
            CakePurchaseViewModel(
                bakersFeverApplication().container.productRepository
            )
        }
    }
}

fun CreationExtras.bakersFeverApplication(): BakersFeverApplication =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as BakersFeverApplication)

