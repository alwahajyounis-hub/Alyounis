package com.restoration.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.restoration.app.data.local.ProjectEntity
import com.restoration.app.data.local.UserEntity
import com.restoration.app.ui.RestorationViewModel
import com.restoration.app.ui.theme.DeepGreenLight
import com.restoration.app.ui.theme.NavyPrimaryLight
import com.restoration.app.ui.theme.RestorationTheme
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun RestorationAppRoot(viewModel: RestorationViewModel) {
    val isDarkMode by viewModel.isDarkMode.collectAsState()

    RestorationTheme(darkTheme = isDarkMode) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            var isLoggedIn by remember { mutableStateOf(false) }

            AnimatedContent(
                targetState = isLoggedIn,
                transitionSpec = {
                    fadeIn(animationSpec = tween(320)) togetherWith fadeOut(animationSpec = tween(250))
                },
                label = "AuthTransition"
            ) { loggedIn ->
                if (!loggedIn) {
                    LoginScreen(onLoginSuccess = { isLoggedIn = true })
                } else {
                    MainMixedNavigationScreen(
                        viewModel = viewModel,
                        onLogout = { isLoggedIn = false }
                    )
                }
            }
        }
    }
}

// ==================== 1. شاشة تسجيل الدخول ====================
@Composable
fun LoginScreen(onLoginSuccess: () -> Unit) {
    var phoneOrEmail by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(NavyPrimaryLight, DeepGreenLight)
                )
            )
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                    modifier = Modifier.size(68.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.HomeWork,
                            contentDescription = "شعار التطبيق",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                Text(
                    text = "restoration",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "إدارة أعمال الإكساء وترميم المنازل باحترافية",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = phoneOrEmail,
                    onValueChange = { phoneOrEmail = it; errorMsg = null },
                    label = { Text("رقم الهاتف أو البريد الإلكتروني") },
                    leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; errorMsg = null },
                    label = { Text("كلمة المرور") },
                    leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorMsg != null) {
                    Text(
                        text = errorMsg!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Button(
                    onClick = {
                        if (phoneOrEmail.isBlank() || password.isBlank()) {
                            errorMsg = "يرجى إدخال بيانات الدخول أو استخدام الدخول السريع"
                        } else {
                            onLoginSuccess()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("تسجيل الدخول", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onLoginSuccess,
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary)
                ) {
                    Text("دخول سريع للمعاينة", color = MaterialTheme.colorScheme.secondary)
                }
            }
        }
    }
}

// ==================== 2. الملاحة المختلطة (Drawer + BottomBar) ====================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainMixedNavigationScreen(
    viewModel: RestorationViewModel,
    onLogout: () -> Unit
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val projects by viewModel.projects.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val isDarkMode by viewModel.isDarkMode.collectAsState()

    var selectedTab by remember { mutableIntStateOf(1) }
    var editingProject by remember { mutableStateOf<ProjectEntity?>(null) }
    var showAddEditDialog by remember { mutableStateOf(false) }

    // إغلاق القائمة الجانبية عند الضغط على زر الرجوع
    BackHandler(enabled = drawerState.isOpen) {
        scope.launch { drawerState.close() }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MaterialTheme.colorScheme.surface
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .padding(20.dp)
                ) {
                    Column {
                        Text(
                            text = "restoration",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = userProfile?.fullName ?: "م. يونس - اليونس للإكساء",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                NavigationDrawerItem(
                    icon = { Icon(Icons.Outlined.Dashboard, null) },
                    label = { Text("لوحة المتابعة الرئيسية") },
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0; scope.launch { drawerState.close() } }
                )
                NavigationDrawerItem(
                    icon = { Icon(Icons.Outlined.FormatListBulleted, null) },
                    label = { Text("قوائم الإكساء والترميم") },
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1; scope.launch { drawerState.close() } }
                )
                NavigationDrawerItem(
                    icon = { Icon(Icons.Outlined.AccountCircle, null) },
                    label = { Text("الملف الشخصي") },
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2; scope.launch { drawerState.close() } }
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.DarkMode, contentDescription = null)
                        Spacer(Modifier.width(12.dp))
                        Text("الوضع المظلم")
                    }
                    Switch(
                        checked = isDarkMode,
                        onCheckedChange = { viewModel.toggleDarkMode(it) }
                    )
                }
                Spacer(Modifier.weight(1f))
                NavigationDrawerItem(
                    icon = { Icon(Icons.Outlined.Logout, null, tint = MaterialTheme.colorScheme.error) },
                    label = { Text("تسجيل الخروج", color = MaterialTheme.colorScheme.error) },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        onLogout()
                    }
                )
                Spacer(Modifier.height(16.dp))
            }
        }
    ) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = when (selectedTab) {
                                0 -> "restoration • الرئيسية"
                                1 -> "قوائم الإكساء والترميم"
                                else -> "الملف الشخصي"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Filled.Menu, contentDescription = "القائمة الجانبية")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = Color.White,
                        navigationIconContentColor = MaterialTheme.colorScheme.primary
                    )
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 6.dp
                ) {
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = { Icon(Icons.Filled.Dashboard, contentDescription = "الرئيسية") },
                        label = { Text("الرئيسية") }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = { Icon(Icons.Filled.HomeRepairService, contentDescription = "الخدمات") },
                        label = { Text("الإكساء والترميم") }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        icon = { Icon(Icons.Filled.Person, contentDescription = "حسابي") },
                        label = { Text("الملف الشخصي") }
                    )
                }
            },
            floatingActionButton = {
                if (selectedTab == 0 || selectedTab == 1) {
                    ExtendedFloatingActionButton(
                        onClick = {
                            editingProject = null
                            showAddEditDialog = true
                        },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                        text = { Text("إضافة مشروع", fontWeight = FontWeight.Bold) }
                    )
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = {
                        fadeIn(tween(260)) togetherWith fadeOut(tween(200))
                    },
                    label = "TabTransition"
                ) { tab ->
                    when (tab) {
                        0 -> HomeDashboardScreen(
                            projects = projects,
                            onNavigateToList = { selectedTab = 1 }
                        )
                        1 -> ProjectsListScreen(
                            projects = projects,
                            onEdit = { project ->
                                editingProject = project
                                showAddEditDialog = true
                            },
                            onDelete = { project ->
                                viewModel.deleteProject(project)
                                scope.launch {
                                    val res = snackbarHostState.showSnackbar(
                                        message = "تم حذف: ${project.title}",
                                        actionLabel = "تراجع",
                                        duration = SnackbarDuration.Short
                                    )
                                    if (res == SnackbarResult.ActionPerformed) {
                                        viewModel.undoDelete()
                                    }
                                }
                            }
                        )
                        2 -> ProfileScreen(
                            userProfile = userProfile,
                            projectsCount = projects.size,
                            isDarkMode = isDarkMode,
                            onSaveProfile = { name, phone, city ->
                                viewModel.updateProfile(name, phone, city)
                            },
                            onToggleDarkMode = { viewModel.toggleDarkMode(it) }
                        )
                    }
                }
            }
        }

        if (showAddEditDialog) {
            val currentEditing = editingProject
            AddEditProjectDialog(
                existingProject = currentEditing,
                onDismiss = { showAddEditDialog = false },
                onSave = { title, serviceType, tier, area, budget, status ->
                    if (currentEditing == null) {
                        viewModel.addProject(title, serviceType, tier, area, budget, status)
                    } else {
                        viewModel.updateProject(
                            currentEditing.copy(
                                title = title,
                                serviceType = serviceType,
                                finishingTier = tier,
                                areaSqm = area,
                                estimatedBudget = budget,
                                status = status
                            )
                        )
                    }
                    showAddEditDialog = false
                }
            )
        }
    }
}

// ==================== 3. الشاشة الرئيسية (لوحة المتابعة) ====================
@Composable
fun HomeDashboardScreen(
    projects: List<ProjectEntity>,
    onNavigateToList: () -> Unit
) {
    val activeCount = projects.count { it.status == "قيد التنفيذ" }
    val totalBudget = projects.sumOf { it.estimatedBudget }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "ملخص الأعمال والمشاريع",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("المشاريع النشطة", color = Color.White.copy(alpha = 0.8f))
                            Text(
                                "$activeCount مشاريع",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("إجمالي الميزانيات", color = Color.White.copy(alpha = 0.8f))
                            Text(
                                "$${String.format(Locale.US, "%,.0f", totalBudget)}",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "أحدث طلبات الإكساء والترميم",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = onNavigateToList) {
                    Text("عرض الكل", color = MaterialTheme.colorScheme.secondary)
                }
            }
        }

        if (projects.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "لا توجد مشاريع مضافة حالياً. اضغط على زر (إضافة مشروع) للبدء.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
        } else {
            items(projects.take(3), key = { it.projectId }) { project ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    ListItem(
                        headlineContent = { Text(project.title, fontWeight = FontWeight.SemiBold) },
                        supportingContent = {
                            Text("${project.serviceType} • فئة ${project.finishingTier} • ${project.areaSqm} م²")
                        },
                        trailingContent = {
                            AssistChip(
                                onClick = onNavigateToList,
                                label = { Text(project.status) }
                            )
                        }
                    )
                }
            }
        }
    }
}

// ==================== 4. شاشة القوائم (إضافة / تعديل / حذف) ====================
@Composable
fun ProjectsListScreen(
    projects: List<ProjectEntity>,
    onEdit: (ProjectEntity) -> Unit,
    onDelete: (ProjectEntity) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("الكل") }
    var projectToConfirmDelete by remember { mutableStateOf<ProjectEntity?>(null) }

    val filters = listOf("الكل", "إكساء", "ترميم منازل")
    val filteredList = remember(projects, searchQuery, selectedFilter) {
        projects.filter { item ->
            (selectedFilter == "الكل" || item.serviceType == selectedFilter) &&
                (searchQuery.isBlank() ||
                    item.title.contains(searchQuery, ignoreCase = true) ||
                    item.finishingTier.contains(searchQuery, ignoreCase = true))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("ابحث باسم المشروع أو المنطقة...") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(10.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filters) { filter ->
                FilterChip(
                    selected = selectedFilter == filter,
                    onClick = { selectedFilter = filter },
                    label = { Text(filter) }
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        if (filteredList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 84.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "لا توجد مشاريع مطابقة للبحث",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 84.dp)
            ) {
                items(filteredList, key = { it.projectId }) { project ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer
                                    ) {
                                        Text(
                                            text = project.serviceType,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            style = MaterialTheme.typography.labelMedium,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant
                                    ) {
                                        Text(
                                            text = project.status,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            style = MaterialTheme.typography.labelMedium,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                Row {
                                    IconButton(onClick = { onEdit(project) }) {
                                        Icon(
                                            Icons.Outlined.Edit,
                                            contentDescription = "تعديل",
                                            tint = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                    IconButton(onClick = { projectToConfirmDelete = project }) {
                                        Icon(
                                            Icons.Outlined.Delete,
                                            contentDescription = "حذف",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }

                            Text(
                                text = project.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "الفئة: ${project.finishingTier}  |  المساحة: ${project.areaSqm} م²  |  التقدير: $${String.format(Locale.US, "%,.0f", project.estimatedBudget)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    projectToConfirmDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { projectToConfirmDelete = null },
            title = { Text("تأكيد حذف المشروع") },
            text = { Text("هل أنت متأكد من حذف «${target.title}»؟ يمكنك التراجع خلال ثوانٍ بعد الحذف.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDelete(target)
                        projectToConfirmDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("حذف")
                }
            },
            dismissButton = {
                TextButton(onClick = { projectToConfirmDelete = null }) {
                    Text("إلغاء")
                }
            }
        )
    }
}

// ==================== 5. نافذة الإضافة والتعديل ====================
@Composable
fun AddEditProjectDialog(
    existingProject: ProjectEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Double, Double, String) -> Unit
) {
    var title by remember(existingProject) { mutableStateOf(existingProject?.title ?: "") }
    var serviceType by remember(existingProject) { mutableStateOf(existingProject?.serviceType ?: "إكساء") }
    var tier by remember(existingProject) { mutableStateOf(existingProject?.finishingTier ?: "وسط") }
    var status by remember(existingProject) { mutableStateOf(existingProject?.status ?: "قيد التنفيذ") }
    var areaText by remember(existingProject) { mutableStateOf(existingProject?.areaSqm?.toString() ?: "100") }
    var budgetText by remember(existingProject) { mutableStateOf(existingProject?.estimatedBudget?.toString() ?: "15000") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (existingProject == null) "إضافة مشروع جديد" else "تعديل بيانات المشروع",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; errorMsg = null },
                    label = { Text("عنوان المشروع والموقع") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("نوع الخدمة:", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("إكساء", "ترميم منازل")) { type ->
                        FilterChip(
                            selected = serviceType == type,
                            onClick = { serviceType = type },
                            label = { Text(type) }
                        )
                    }
                }

                Text("مستوى التشطيب:", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("اقتصادي", "وسط", "ديلوكس")) { t ->
                        FilterChip(
                            selected = tier == t,
                            onClick = { tier = t },
                            label = { Text(t) }
                        )
                    }
                }

                Text("حالة المشروع:", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("قيد التنفيذ", "مكتمل")) { s ->
                        FilterChip(
                            selected = status == s,
                            onClick = { status = s },
                            label = { Text(s) }
                        )
                    }
                }

                OutlinedTextField(
                    value = areaText,
                    onValueChange = { areaText = it; errorMsg = null },
                    label = { Text("المساحة (م²)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = budgetText,
                    onValueChange = { budgetText = it; errorMsg = null },
                    label = { Text("الميزانية التقديرية ($)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorMsg != null) {
                    Text(
                        text = errorMsg!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val area = areaText.replace(',', '.').toDoubleOrNull()
                    val budget = budgetText.replace(',', '.').toDoubleOrNull()
                    when {
                        title.isBlank() -> errorMsg = "يرجى إدخال عنوان المشروع"
                        area == null || area <= 0.0 -> errorMsg = "يرجى إدخال مساحة صحيحة أكبر من صفر"
                        budget == null || budget < 0.0 -> errorMsg = "يرجى إدخال ميزانية صحيحة"
                        else -> onSave(title, serviceType, tier, area, budget, status)
                    }
                }
            ) {
                Text("حفظ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}

// ==================== 6. شاشة الملف الشخصي ====================
@Composable
fun ProfileScreen(
    userProfile: UserEntity?,
    projectsCount: Int,
    isDarkMode: Boolean,
    onSaveProfile: (String, String, String) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit
) {
    var isEditing by remember { mutableStateOf(false) }
    var nameInput by remember(userProfile) { mutableStateOf(userProfile?.fullName ?: "م. يونس - اليونس للإكساء") }
    var phoneInput by remember(userProfile) { mutableStateOf(userProfile?.phone ?: "+963 9XX XXX XXX") }
    var cityInput by remember(userProfile) { mutableStateOf(userProfile?.city ?: "حماة - سوريا") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(56.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Filled.Person,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(
                            text = userProfile?.fullName ?: nameInput,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = userProfile?.city ?: cityInput,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                HorizontalDivider()

                if (isEditing) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("الاسم الكامل") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = phoneInput,
                        onValueChange = { phoneInput = it },
                        label = { Text("رقم الهاتف / واتساب") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = cityInput,
                        onValueChange = { cityInput = it },
                        label = { Text("المدينة") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                nameInput = userProfile?.fullName ?: nameInput
                                phoneInput = userProfile?.phone ?: phoneInput
                                cityInput = userProfile?.city ?: cityInput
                                isEditing = false
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("إلغاء")
                        }
                        Button(
                            onClick = {
                                if (nameInput.isNotBlank()) {
                                    onSaveProfile(nameInput, phoneInput, cityInput)
                                    isEditing = false
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("حفظ التعديلات")
                        }
                    }
                } else {
                    Text("الهاتف: ${userProfile?.phone ?: phoneInput}")
                    Text("عدد المشاريع المسجلة: $projectsCount")
                    OutlinedButton(
                        onClick = { isEditing = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Outlined.Edit, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("تعديل الملف الشخصي")
                    }
                }
            }
        }

        Card(shape = RoundedCornerShape(16.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("الوضع المظلم (Dark Mode)", fontWeight = FontWeight.SemiBold)
                    Text(
                        "تبديل فوري بين الوضع الفاتح والداكن",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = isDarkMode,
                    onCheckedChange = onToggleDarkMode
                )
            }
        }
    }
}
