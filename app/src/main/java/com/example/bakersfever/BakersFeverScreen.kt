@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3Api::class)

package com.example.bakersfever

import android.util.Log
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navigation
import com.example.bakersfever.data.user.PreferencesManager
import com.example.bakersfever.ui.CakeDetails
import com.example.bakersfever.ui.Cart
import com.example.bakersfever.ui.MemberShip.ClaimVoucherPage
import com.example.bakersfever.ui.MemberShip.MemberShipPage
import com.example.bakersfever.ui.MemberShip.MyVoucherPage
import com.example.bakersfever.ui.PaymentScreen
import com.example.bakersfever.ui.PreOrderScreen
import com.example.bakersfever.ui.admin.AdminEditorScreen
import com.example.bakersfever.ui.admin.AdminEditorViewModel
import com.example.bakersfever.ui.admin.AdminOrderDetailScreen
import com.example.bakersfever.ui.admin.AdminOrderScreen
import com.example.bakersfever.ui.admin.CategoryEditScreen
import com.example.bakersfever.ui.admin.CategoryEntryScreen
import com.example.bakersfever.ui.admin.ProductEditScreen
import com.example.bakersfever.ui.admin.ProductEntryScreen
import com.example.bakersfever.ui.admin.ProductEntryViewModel
import com.example.bakersfever.ui.admin.ReportScreen
import com.example.bakersfever.ui.login.Login
import com.example.bakersfever.ui.login.RegisterPage
import com.example.bakersfever.ui.order.UserOrderDetailScreen
import com.example.bakersfever.ui.order.UserOrderScreen
import com.example.bakersfever.ui.profile.AboutUsPage
import com.example.bakersfever.ui.profile.ProfilePage
import com.example.bakersfever.ui.theme.NavBarColor
import com.example.bakersfever.ui.viewmodel.AppViewModelProvider
import com.example.bakersfever.ui.viewmodel.CakePurchaseViewModel
import com.example.bakersfever.ui.viewmodel.CartAndPaymentViewModel
import com.example.bakersfever.ui.viewmodel.OrderViewModel
import com.example.bakersfever.ui.viewmodel.UserViewModel

enum class BakersFeverScreens(@StringRes val title: Int) {
    //WITH NAVIGATION BAR
    PRE_ORDER_MENU(R.string.pre_order), CART(R.string.cart), USER_ORDERS(R.string.orders), MEMBERSHIP(
        R.string.member
    ),
    MY_VOUCHER(R.string.my_voucher), CLAIM_VOUCHER(R.string.claim_voucher), ABOUT_US(R.string.about_us_title), PROFILE(
        R.string.profile
    ),
    ADMIN_ORDERS(title = R.string.orders), ADMIN_EDIT_MENU(title = R.string.admin_editor), ADMIN_REPORTS(
        title = R.string.admin_report
    ),
    ADMIN_EDIT_CATEGORY(title = R.string.admin_edit_category), ADMIN_EDIT_ITEM(title = R.string.admin_edit_item),

    //WITHOUT NAVIGATION BAR
    LOGIN(R.string.login), REGISTER(R.string.login), PAYMENT(R.string.login), CAKE_DETAILS(R.string.cake_detail), USER_ORDERS_DETAIL(
        R.string.login
    ),
    ADMIN_ORDERS_DETAIL(R.string.login), ADMIN_ADD_CATEGORY(title = R.string.admin_add_category), ADMIN_ADD_ITEM(
        title = R.string.admin_add_item
    ),
}

@Composable
fun BakersFeverBottomNav(
    navController: NavHostController,
    currentScreen: BakersFeverScreens,
    modifier: Modifier = Modifier
) {
    BottomAppBar(modifier = Modifier.clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
        containerColor = NavBarColor,
        actions = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomNavItem(
                    icon = Icons.Outlined.Favorite,
                    text = "Pre-order",
                    currentScreen = currentScreen,
                    nextScreen = BakersFeverScreens.PRE_ORDER_MENU,
                    navController = navController
                )

                BottomNavItem(
                    icon = Icons.Outlined.Menu,
                    text = "Orders",
                    currentScreen = currentScreen,
                    nextScreen = BakersFeverScreens.USER_ORDERS,
                    navController = navController
                )
                BottomNavItem(
                    icon = Icons.Outlined.ShoppingCart,
                    text = "Cart",
                    currentScreen = currentScreen,
                    nextScreen = BakersFeverScreens.CART,
                    navController = navController
                )
                BottomNavItem(
                    icon = Icons.Outlined.Favorite,
                    text = "Member",
                    currentScreen = currentScreen,
                    nextScreen = BakersFeverScreens.MEMBERSHIP,
                    navController = navController
                )
                BottomNavItem(
                    icon = Icons.Outlined.AccountCircle,
                    text = "Me",
                    currentScreen = currentScreen,
                    nextScreen = BakersFeverScreens.PROFILE,
                    navController = navController
                )
            }
        })
}

@Composable
fun BakersFeverBottomNavForAdmin(
    navController: NavHostController,
    currentScreen: BakersFeverScreens,
    modifier: Modifier = Modifier
) {
    BottomAppBar(modifier = Modifier.clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
        containerColor = NavBarColor,
        actions = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically

            ) {
                BottomNavItem(
                    icon = Icons.Outlined.Menu,
                    text = "Orders",
                    currentScreen = currentScreen,
                    nextScreen = BakersFeverScreens.ADMIN_ORDERS,
                    navController = navController
                )
                BottomNavItem(
                    icon = Icons.Outlined.Edit,
                    text = "Editor",
                    currentScreen = currentScreen,
                    nextScreen = BakersFeverScreens.ADMIN_EDIT_MENU,
                    navController = navController
                )
                BottomNavItem(
                    icon = Icons.Outlined.Favorite,
                    text = "Reports",
                    currentScreen = currentScreen,
                    nextScreen = BakersFeverScreens.ADMIN_REPORTS,
                    navController = navController
                )
                BottomNavItem(
                    icon = Icons.Outlined.AccountCircle,
                    text = "Me",
                    currentScreen = currentScreen,
                    nextScreen = BakersFeverScreens.PROFILE,
                    navController = navController
                )
            }
        })
}

@Composable
fun BottomNavItem(
    icon: ImageVector,
    text: String,
    currentScreen: BakersFeverScreens,
    nextScreen: BakersFeverScreens,
    navController: NavHostController
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IconButton(onClick = {
            if (currentScreen != nextScreen) {
                navController.navigate(route = nextScreen.name) {
                    popUpTo(route = currentScreen.name) {
                        inclusive = true
                    }
                }
            }
        }) {
            Icon(icon, contentDescription = text, tint = Color.Black)
        }
        Text(text = text, color = Color.Black, modifier = Modifier.padding(bottom = 8.dp))
    }
}

//test push
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainTopAppBar(
    currentScreen: BakersFeverScreens,
    canNavigateBack: Boolean,
    navigateUp: () -> Unit,
) {
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White),
        navigationIcon = {
            if (canNavigateBack) {
                IconButton(onClick = navigateUp) {
                    Icon(
                        imageVector = Icons.Filled.ArrowBack,
                        contentDescription = "Back Button",
                        tint = Color.Black
                    )
                }
            }
        },
        title = {
            if (canNavigateBack) return@TopAppBar
            Column(
                Modifier.width(130.dp),
                verticalArrangement = Arrangement.SpaceEvenly,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    stringResource(id = currentScreen.title),
                    color = Color.Black,
                    fontWeight = FontWeight.Bold
                )
                Divider(
                    thickness = 5.dp,
                    color = Color.Black,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                )
            }
        },
    )
}

@Composable
fun BakersFeverApp(
    navController: NavHostController = rememberNavController()
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentScreen = BakersFeverScreens.valueOf(
        backStackEntry?.destination?.route ?: BakersFeverScreens.LOGIN.name
    )
    val preferencesManager = PreferencesManager(LocalContext.current)
    val isLogin = preferencesManager.getData("login", false)
    val phoneNumber = preferencesManager.phoneFlow.collectAsState()

    val userAccountViewModel: UserViewModel = viewModel(factory = AppViewModelProvider.Factory)
    val cakeViewModel: CakePurchaseViewModel = viewModel(factory = AppViewModelProvider.Factory)
    val cartViewModel: CartAndPaymentViewModel = viewModel(factory = AppViewModelProvider.Factory)
    val userOrderViewModel: OrderViewModel = viewModel(factory = AppViewModelProvider.Factory)
    val productEntryViewModel: ProductEntryViewModel =
        viewModel(factory = AppViewModelProvider.Factory)
    val checkAdmin = preferencesManager.getData("admin", false) ?: false
    val adminOrderViewModel: OrderViewModel = viewModel(factory = AppViewModelProvider.Factory)
    val sharedAdminViewModel: AdminEditorViewModel = viewModel(factory = AppViewModelProvider.Factory)

    Scaffold(containerColor = Color.White, topBar = {
        if (currentScreen !in listOf(
                BakersFeverScreens.LOGIN, BakersFeverScreens.REGISTER
            )
        ) {
            MainTopAppBar(currentScreen = currentScreen,
                canNavigateBack = navController.previousBackStackEntry != null,
                navigateUp = {
                    navController.navigateUp()
                    cartViewModel.detectIsBackFromPayment()
                })
        }
    }, bottomBar = {
        if (currentScreen in listOf(
                BakersFeverScreens.PRE_ORDER_MENU,
                BakersFeverScreens.CART,
                BakersFeverScreens.USER_ORDERS,
                BakersFeverScreens.MEMBERSHIP,
                BakersFeverScreens.PROFILE,
            ) && !checkAdmin
        ) {
            BakersFeverBottomNav(navController, currentScreen)
        } else if (currentScreen in listOf(
                BakersFeverScreens.ADMIN_REPORTS,
                BakersFeverScreens.ADMIN_EDIT_MENU,
                BakersFeverScreens.ADMIN_ORDERS,
                BakersFeverScreens.PROFILE,
            ) && checkAdmin
        ) {
            BakersFeverBottomNavForAdmin(navController, currentScreen)
        }
    }) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = if (isLogin == false) BakersFeverScreens.LOGIN.name else {
                if (checkAdmin) "admin" else "user"
            }.also {
                userAccountViewModel.getUser(phoneNumber.value)
            },
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(route = BakersFeverScreens.LOGIN.name) {
                Login(
                    onRegisterClick = { navController.navigate(BakersFeverScreens.REGISTER.name) },
                    userAccountViewModel,
                    onLoginClick = {
                        if (userAccountViewModel.getIsAdmin()) {
                            navController.navigate("admin") {
                                popUpTo(route = currentScreen.name) {
                                    inclusive = true
                                }
                            }
                        } else {
                            navController.navigate("user") {
                                popUpTo(route = currentScreen.name) {
                                    inclusive = true
                                }
                            }
                        }
                    },
                    preferencesManager
                )
            }

            composable(route = BakersFeverScreens.REGISTER.name) {
                RegisterPage(
                    onLoginClick = { navController.navigate(BakersFeverScreens.LOGIN.name) },
                    onRegisterClick = { navController.navigate("user") },
                    userAccountViewModel,
                    preferencesManager
                )
            }

            userNavGraph(
                navController = navController,
                userAccountViewModel,
                userOrderViewModel,
                cakeViewModel,
                cartViewModel,
                preferencesManager,
                productEntryViewModel,
            )

            adminNavGraph(
                navController = navController,
                userAccountViewModel,
                adminOrderViewModel,
                preferencesManager,
                productEntryViewModel,
                sharedAdminViewModel,
                cakeViewModel
            )
        }
    }
}

fun NavGraphBuilder.userNavGraph(
    navController: NavHostController,
    userAccountViewModel: UserViewModel,
    userOrderViewModel: OrderViewModel,
    cakeViewModel: CakePurchaseViewModel,
    cartViewModel: CartAndPaymentViewModel,
    preferencesManager: PreferencesManager,
    productEntryViewModel: ProductEntryViewModel,
) {
    navigation(
        startDestination = BakersFeverScreens.PRE_ORDER_MENU.name, route = "user"
    ) {
        composable(route = BakersFeverScreens.PROFILE.name) {
            ProfilePage(
                onClickAboutUs = { navController.navigate(BakersFeverScreens.ABOUT_US.name) },
                onLogout = {
                    navController.navigate(BakersFeverScreens.LOGIN.name)
                },
                userAccountViewModel,
                preferencesManager
            )
        }

        //NORMAL USER
        composable(route = BakersFeverScreens.USER_ORDERS.name) {
            val phone = preferencesManager.getData("phone", "") ?: ""
            userOrderViewModel.fetchOrderDetails(phone)
            UserOrderScreen(
                { navController.navigate(BakersFeverScreens.USER_ORDERS_DETAIL.name) },
                userOrderViewModel,
            )
        }
        composable(route = BakersFeverScreens.USER_ORDERS_DETAIL.name) {
            UserOrderDetailScreen(userOrderViewModel)
        }

        composable(route = BakersFeverScreens.PRE_ORDER_MENU.name) {
            PreOrderScreen(
                onItemClick = { navController.navigate(BakersFeverScreens.CAKE_DETAILS.name) },
                cakeViewModel
            )
        }
        composable(route = BakersFeverScreens.ABOUT_US.name) {
            AboutUsPage()
        }
        composable(route = BakersFeverScreens.CAKE_DETAILS.name) {
            CakeDetails(
                clickPayment = { navController.navigate(BakersFeverScreens.PAYMENT.name) },
                cakeViewModel,
                cartViewModel
            )
        }
        composable(route = BakersFeverScreens.CART.name) {
            Cart(
                clickForShop = { navController.navigate(BakersFeverScreens.PRE_ORDER_MENU.name){
                    popUpTo(route = BakersFeverScreens.CART.name){
                        inclusive = true
                    }
                } },
                clickPayment = {
                    cartViewModel.isFromDetails(true)
                    navController.navigate(BakersFeverScreens.PAYMENT.name)
                },
                cartViewModel
            )
        }
        composable(route = BakersFeverScreens.PAYMENT.name) {
            val backStackEntry by navController.currentBackStackEntryAsState()
            val currentScreen = BakersFeverScreens.valueOf(
                backStackEntry?.destination?.route ?: BakersFeverScreens.PAYMENT.name
            )
            Log.i("currentScreen",currentScreen.name)
            PaymentScreen(
                cartViewModel,
                userOrderViewModel,
                userAccountViewModel,
                preferencesManager,
                onVoucherClicked = {
                    userAccountViewModel.isFromPayment(true)
                    navController.navigate(BakersFeverScreens.MY_VOUCHER.name)
                },
                onPaymentClicked = {
                    val isOneTime = (cartViewModel.buyOneItem.value != null)
                    Log.i("isOneTime", isOneTime.toString())
                    Log.i("buyOne", cartViewModel.buyOneItem.value.toString())
                    Log.i("_buyOne", cartViewModel._buyOneItem.value.toString())
                    navController.navigate(BakersFeverScreens.USER_ORDERS.name){
                        popUpTo(if(isOneTime) BakersFeverScreens.PRE_ORDER_MENU.name else BakersFeverScreens.CART.name){
                            inclusive = true
                        }
                    }
                },
            )
        }
        composable(route = BakersFeverScreens.MEMBERSHIP.name) {
            MemberShipPage(
                onMyVoucher = { navController.navigate(BakersFeverScreens.MY_VOUCHER.name) },
                onVoucher = { navController.navigate(BakersFeverScreens.CLAIM_VOUCHER.name) },
                viewModel = userAccountViewModel
            )
        }
        composable(route = BakersFeverScreens.MY_VOUCHER.name) {
            MyVoucherPage(userAccountViewModel, cartViewModel,
                onClickAction = {
                    navController.navigate(BakersFeverScreens.PRE_ORDER_MENU.name) {
                        popUpTo(route = BakersFeverScreens.MEMBERSHIP.name) {
                            inclusive = true
                        }
                    }
                },
                onClickBackPayment = { navController.navigateUp() }
            )
        }
        composable(route = BakersFeverScreens.CLAIM_VOUCHER.name) {
            ClaimVoucherPage(userAccountViewModel,
                onClickActivity = { navController.navigate(BakersFeverScreens.MEMBERSHIP.name){
                    popUpTo(route = BakersFeverScreens.MEMBERSHIP.name){
                        inclusive = true
                    }
                } })
        }
    }
}

fun NavGraphBuilder.adminNavGraph(
    navController: NavHostController,
    userAccountViewModel: UserViewModel,
    adminOrderViewModel: OrderViewModel,
    preferencesManager: PreferencesManager,
    productEntryViewModel: ProductEntryViewModel,
    sharedAdminViewModel: AdminEditorViewModel,
    cakeViewModel: CakePurchaseViewModel
) {
    navigation(startDestination = BakersFeverScreens.ADMIN_ORDERS.name, route = "admin") {
        composable(route = BakersFeverScreens.PROFILE.name) {
            ProfilePage(
                onClickAboutUs = { navController.navigate(BakersFeverScreens.ABOUT_US.name) },
                onLogout = {
                    navController.navigate(BakersFeverScreens.LOGIN.name)
                },
                userAccountViewModel,
                preferencesManager
            )
        }

        //ADMIN
        composable(route = BakersFeverScreens.ADMIN_ORDERS.name) {
            val phone = preferencesManager.getData("phone", "") ?: ""
            adminOrderViewModel.fetchOrderDetails(phone)
            AdminOrderScreen(
                adminOrderViewModel,
            ) { navController.navigate(BakersFeverScreens.ADMIN_ORDERS_DETAIL.name) }
        }
        composable(route = BakersFeverScreens.ADMIN_ORDERS_DETAIL.name) {
            AdminOrderDetailScreen(orderViewModel = adminOrderViewModel)
        }

        composable(route = BakersFeverScreens.ADMIN_REPORTS.name) {
            ReportScreen(cakeViewModel)
        }

        composable(route = BakersFeverScreens.ADMIN_ADD_CATEGORY.name) {
            CategoryEntryScreen(navigateBack = { navController.popBackStack() },
                productEntryViewModel)
        }/*        composable(route = BakersFeverScreens.LOGIN.name) {
                    Login(
                        onRegisterClick = { navController.navigate(BakersFeverScreens.ADMIN_ORDERS.name) },
                        userAccountViewModel,
                        onLoginClick = { navController.navigate(BakersFeverScreens.PRE_ORDER_MENU.name) })
                }*/

        composable(route = BakersFeverScreens.ADMIN_ADD_ITEM.name) {
            ProductEntryScreen(navigateBack = { navController.popBackStack() },
                productEntryViewModel)
        }

        composable(route = BakersFeverScreens.ADMIN_EDIT_MENU.name) {
            AdminEditorScreen(
                sharedAdminViewModel,
                navigateToAddItem = { navController.navigate(BakersFeverScreens.ADMIN_ADD_ITEM.name) },
                navigateToAddCategory = { navController.navigate(BakersFeverScreens.ADMIN_ADD_CATEGORY.name) },
                onNavigateToItemEdit = { navController.navigate(BakersFeverScreens.ADMIN_EDIT_ITEM.name) },
                onNavigateToCategoryEdit = { navController.navigate(BakersFeverScreens.ADMIN_EDIT_CATEGORY.name) }
            )
        }

        composable(route = BakersFeverScreens.ADMIN_EDIT_CATEGORY.name) {
            CategoryEditScreen(
                navigateBack = { navController.popBackStack() },
                sharedAdminViewModel,)
        }

        composable(route = BakersFeverScreens.ADMIN_EDIT_ITEM.name) {
            ProductEditScreen(
                navigateBack = { navController.popBackStack() },
                sharedAdminViewModel)
        }

    }
}

