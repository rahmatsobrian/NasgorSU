package org.nasgorsu.nasgorsu.di

import coil.ImageLoader
import java.io.File
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import me.zhanghai.android.appiconloader.coil.AppIconFetcher
import me.zhanghai.android.appiconloader.coil.AppIconKeyer
import okhttp3.Cache
import okhttp3.OkHttpClient
import org.nasgorsu.nasgorsu.BuildConfig
import org.nasgorsu.nasgorsu.data.AppSettingsRepository
import org.nasgorsu.nasgorsu.data.application.ApplicationControlRepository
import org.nasgorsu.nasgorsu.data.application.DynamicManagerRepository
import org.nasgorsu.nasgorsu.data.count.CountRepository
import org.nasgorsu.nasgorsu.data.download.DownloadRepository
import org.nasgorsu.nasgorsu.data.file.ModuleFileRepository
import org.nasgorsu.nasgorsu.data.flash.FlashRepository
import org.nasgorsu.nasgorsu.data.kernel.KernelRepository
import org.nasgorsu.nasgorsu.data.kernel.UmountRepository
import org.nasgorsu.nasgorsu.data.logging.BugreportRepository
import org.nasgorsu.nasgorsu.data.logging.SulogRepository
import org.nasgorsu.nasgorsu.data.module.ModuleActionRepository
import org.nasgorsu.nasgorsu.data.module.ModuleCatalogRepository
import org.nasgorsu.nasgorsu.data.module.ModuleIconRepository
import org.nasgorsu.nasgorsu.data.module.ModulePreferencesRepository
import org.nasgorsu.nasgorsu.data.module.ModuleReleaseRepository
import org.nasgorsu.nasgorsu.data.module.ModuleRepository
import org.nasgorsu.nasgorsu.data.module.RepositorySourceStore
import org.nasgorsu.nasgorsu.data.module.registry.KernelSuRegistryRepository
import org.nasgorsu.nasgorsu.data.network.NetworkRequestRepository
import org.nasgorsu.nasgorsu.data.network.NetworkStatusRepository
import org.nasgorsu.nasgorsu.data.network.WebResourceRepository
import org.nasgorsu.nasgorsu.data.packageinfo.AppIconDataSource
import org.nasgorsu.nasgorsu.data.packageinfo.InstalledPackageCache
import org.nasgorsu.nasgorsu.data.packageinfo.InstalledPackageRepository
import org.nasgorsu.nasgorsu.data.packageinfo.RootServiceRepository
import org.nasgorsu.nasgorsu.data.packageinfo.SuperUserRepository
import org.nasgorsu.nasgorsu.data.profile.ProfileRepository
import org.nasgorsu.nasgorsu.data.profile.ProfileTemplateRepository
import org.nasgorsu.nasgorsu.data.script.ScriptRepository
import org.nasgorsu.nasgorsu.data.settings.LocaleHelper
import org.nasgorsu.nasgorsu.data.settings.LocaleRepository
import org.nasgorsu.nasgorsu.data.settings.SettingsPlatformRepository
import org.nasgorsu.nasgorsu.data.shell.KsuCliRepository
import org.nasgorsu.nasgorsu.data.shell.ShortcutRepository
import org.nasgorsu.nasgorsu.data.startup.ApplicationInitializationRepository
import org.nasgorsu.nasgorsu.data.startup.StartupRepository
import org.nasgorsu.nasgorsu.data.susfs.SuSFSConfigHelper
import org.nasgorsu.nasgorsu.data.susfs.SuSFSRepository
import org.nasgorsu.nasgorsu.data.system.HomeRuntimeRepository
import org.nasgorsu.nasgorsu.data.system.HomeStateRepository
import org.nasgorsu.nasgorsu.data.text.HanziToPinyin
import org.nasgorsu.nasgorsu.data.theme.MonetCompatColorSource
import org.nasgorsu.nasgorsu.data.theme.ThemeRepository
import org.nasgorsu.nasgorsu.data.update.ManagerUpdateRepository
import org.nasgorsu.nasgorsu.data.webui.WebUiRepository
import org.nasgorsu.nasgorsu.domain.text.TextTransliterator
import org.nasgorsu.nasgorsu.domain.usecase.AddModuleRepositoryUseCase
import org.nasgorsu.nasgorsu.domain.usecase.AddUmountPathUseCase
import org.nasgorsu.nasgorsu.domain.usecase.ApplyLanguageUseCase
import org.nasgorsu.nasgorsu.domain.usecase.BackupAllowlistUseCase
import org.nasgorsu.nasgorsu.domain.usecase.CalculateInstalledModuleSizeUseCase
import org.nasgorsu.nasgorsu.domain.usecase.CheckFlashModuleMountUseCase
import org.nasgorsu.nasgorsu.domain.usecase.CheckManagerUpdateUseCase
import org.nasgorsu.nasgorsu.domain.usecase.CleanSulogUseCase
import org.nasgorsu.nasgorsu.domain.usecase.ClearDynamicManagerUseCase
import org.nasgorsu.nasgorsu.domain.usecase.ConfigureSuLogUseCase
import org.nasgorsu.nasgorsu.domain.usecase.ControlAppUseCase
import org.nasgorsu.nasgorsu.domain.usecase.DeleteProfileTemplateUseCase
import org.nasgorsu.nasgorsu.domain.usecase.EnableSulogUseCase
import org.nasgorsu.nasgorsu.domain.usecase.EnqueueDownloadUseCase
import org.nasgorsu.nasgorsu.domain.usecase.EnqueueManagerUpdateUseCase
import org.nasgorsu.nasgorsu.domain.usecase.EnsureManagerInstalledUseCase
import org.nasgorsu.nasgorsu.domain.usecase.ExecuteFlashOperationUseCase
import org.nasgorsu.nasgorsu.domain.usecase.ExecuteModuleActionUseCase
import org.nasgorsu.nasgorsu.domain.usecase.ExportProfileTemplatesUseCase
import org.nasgorsu.nasgorsu.domain.usecase.ExtractModuleIdUseCase
import org.nasgorsu.nasgorsu.domain.usecase.ExtractModuleNameUseCase
import org.nasgorsu.nasgorsu.domain.usecase.FetchRemoteTextUseCase
import org.nasgorsu.nasgorsu.domain.usecase.GenerateBugreportUseCase
import org.nasgorsu.nasgorsu.domain.usecase.GetAppProfileUseCase
import org.nasgorsu.nasgorsu.domain.usecase.GetAppSepolicyUseCase
import org.nasgorsu.nasgorsu.domain.usecase.GetBooleanPreferenceUseCase
import org.nasgorsu.nasgorsu.domain.usecase.GetCatalogModuleUseCase
import org.nasgorsu.nasgorsu.domain.usecase.GetDefaultUmountModulesUseCase
import org.nasgorsu.nasgorsu.domain.usecase.GetHomeBasicInfoUseCase
import org.nasgorsu.nasgorsu.domain.usecase.GetInstallEnvironmentUseCase
import org.nasgorsu.nasgorsu.domain.usecase.GetKernelFeatureSettingsUseCase
import org.nasgorsu.nasgorsu.domain.usecase.GetKernelStatusUseCase
import org.nasgorsu.nasgorsu.domain.usecase.GetLastScriptRunUseCase
import org.nasgorsu.nasgorsu.domain.usecase.GetManagerRuntimeInfoUseCase
import org.nasgorsu.nasgorsu.domain.usecase.GetModuleReadmeUseCase
import org.nasgorsu.nasgorsu.domain.usecase.GetModuleReleaseDetailsUseCase
import org.nasgorsu.nasgorsu.domain.usecase.GetModuleUpdateChangelogUseCase
import org.nasgorsu.nasgorsu.domain.usecase.GetPlatformFeatureStatusUseCase
import org.nasgorsu.nasgorsu.domain.usecase.GetProfileTemplateUseCase
import org.nasgorsu.nasgorsu.domain.usecase.GetStringPreferenceUseCase
import org.nasgorsu.nasgorsu.domain.usecase.GetStringSetPreferenceUseCase
import org.nasgorsu.nasgorsu.domain.usecase.GetSuSFSStatusUseCase
import org.nasgorsu.nasgorsu.domain.usecase.GetSuperUserAppGroupUseCase
import org.nasgorsu.nasgorsu.domain.usecase.ImportAllowlistUseCase
import org.nasgorsu.nasgorsu.domain.usecase.ImportProfileTemplatesUseCase
import org.nasgorsu.nasgorsu.domain.usecase.InitializeApplicationUseCase
import org.nasgorsu.nasgorsu.domain.usecase.IsCatalogModuleCurrentUseCase
import org.nasgorsu.nasgorsu.domain.usecase.IsLateLoadModeUseCase
import org.nasgorsu.nasgorsu.domain.usecase.IsModuleUriAccessibleUseCase
import org.nasgorsu.nasgorsu.domain.usecase.IsNetworkAvailableUseCase
import org.nasgorsu.nasgorsu.domain.usecase.IsSoftRebootPreferredUseCase
import org.nasgorsu.nasgorsu.domain.usecase.IsSystemLanguageSettingsUseCase
import org.nasgorsu.nasgorsu.domain.usecase.LaunchSystemLanguageSettingsUseCase
import org.nasgorsu.nasgorsu.domain.usecase.LoadModuleIconUseCase
import org.nasgorsu.nasgorsu.domain.usecase.LoadSettingsPlatformUseCase
import org.nasgorsu.nasgorsu.domain.usecase.ObserveAssetDownloadUseCase
import org.nasgorsu.nasgorsu.domain.usecase.ObserveCatalogModulesUseCase
import org.nasgorsu.nasgorsu.domain.usecase.ObserveDownloadUseCase
import org.nasgorsu.nasgorsu.domain.usecase.ObserveDynamicManagerStateUseCase
import org.nasgorsu.nasgorsu.domain.usecase.ObserveInstalledModulesUseCase
import org.nasgorsu.nasgorsu.domain.usecase.ObserveKernelFlashUseCase
import org.nasgorsu.nasgorsu.domain.usecase.ObserveModuleCatalogRefreshingUseCase
import org.nasgorsu.nasgorsu.domain.usecase.ObserveProfileTemplateOfflineUseCase
import org.nasgorsu.nasgorsu.domain.usecase.ObserveProfileTemplateRefreshingUseCase
import org.nasgorsu.nasgorsu.domain.usecase.ObserveProfileTemplatesUseCase
import org.nasgorsu.nasgorsu.domain.usecase.ObserveRepositorySourcesUseCase
import org.nasgorsu.nasgorsu.domain.usecase.ObserveStartupStateUseCase
import org.nasgorsu.nasgorsu.domain.usecase.ObserveSulogStateUseCase
import org.nasgorsu.nasgorsu.domain.usecase.ObserveSuperUserStateUseCase
import org.nasgorsu.nasgorsu.domain.usecase.ObserveUmountStateUseCase
import org.nasgorsu.nasgorsu.domain.usecase.PeekOneshotScriptUseCase
import org.nasgorsu.nasgorsu.domain.usecase.PrepareScriptUseCase
import org.nasgorsu.nasgorsu.domain.usecase.RebootUseCase
import org.nasgorsu.nasgorsu.domain.usecase.RefreshDynamicManagerUseCase
import org.nasgorsu.nasgorsu.domain.usecase.RefreshInstalledModulesUseCase
import org.nasgorsu.nasgorsu.domain.usecase.RefreshModuleCatalogUseCase
import org.nasgorsu.nasgorsu.domain.usecase.RefreshProfileTemplatesUseCase
import org.nasgorsu.nasgorsu.domain.usecase.RefreshSulogUseCase
import org.nasgorsu.nasgorsu.domain.usecase.RefreshSuperUsersUseCase
import org.nasgorsu.nasgorsu.domain.usecase.RefreshUmountPathsUseCase
import org.nasgorsu.nasgorsu.domain.usecase.ReleaseScriptUseCase
import org.nasgorsu.nasgorsu.domain.usecase.RemoveModuleRepositoryUseCase
import org.nasgorsu.nasgorsu.domain.usecase.RemovePreferenceUseCase
import org.nasgorsu.nasgorsu.domain.usecase.RemoveUmountPathUseCase
import org.nasgorsu.nasgorsu.domain.usecase.RenameModuleRepositoryUseCase
import org.nasgorsu.nasgorsu.domain.usecase.ResolveModuleUpdateUseCase
import org.nasgorsu.nasgorsu.domain.usecase.RunScriptUseCase
import org.nasgorsu.nasgorsu.domain.usecase.SaveModuleActionLogUseCase
import org.nasgorsu.nasgorsu.domain.usecase.SaveProfileTemplateUseCase
import org.nasgorsu.nasgorsu.domain.usecase.SelectDynamicManagerUseCase
import org.nasgorsu.nasgorsu.domain.usecase.SetAppProfileUseCase
import org.nasgorsu.nasgorsu.domain.usecase.SetAppSepolicyUseCase
import org.nasgorsu.nasgorsu.domain.usecase.SetBooleanPreferenceUseCase
import org.nasgorsu.nasgorsu.domain.usecase.SetDefaultUmountModulesUseCase
import org.nasgorsu.nasgorsu.domain.usecase.SetKernelUmountEnabledUseCase
import org.nasgorsu.nasgorsu.domain.usecase.SetManualDynamicManagerUseCase
import org.nasgorsu.nasgorsu.domain.usecase.SetModuleEnabledUseCase
import org.nasgorsu.nasgorsu.domain.usecase.SetModuleRemovedUseCase
import org.nasgorsu.nasgorsu.domain.usecase.SetSelinuxHideEnabledUseCase
import org.nasgorsu.nasgorsu.domain.usecase.SetShellSuAdbOnlyEnabledUseCase
import org.nasgorsu.nasgorsu.domain.usecase.SetStringPreferenceUseCase
import org.nasgorsu.nasgorsu.domain.usecase.SetStringSetPreferenceUseCase
import org.nasgorsu.nasgorsu.domain.usecase.SetSuEnabledUseCase
import org.nasgorsu.nasgorsu.domain.usecase.StartKernelFlashUseCase
import org.nasgorsu.nasgorsu.domain.usecase.SuSFSConfigUseCase
import org.nasgorsu.nasgorsu.domain.usecase.TakeModuleUriPermissionUseCase
import org.nasgorsu.nasgorsu.domain.usecase.TransliterateTextUseCase
import org.nasgorsu.nasgorsu.domain.usecase.UpdateAppearanceUseCase
import org.nasgorsu.nasgorsu.domain.usecase.UpdateCachedModuleEnabledUseCase
import org.nasgorsu.nasgorsu.domain.usecase.UpdatePlatformSettingUseCase
import org.nasgorsu.nasgorsu.domain.usecase.ValidateSepolicyUseCase
import org.nasgorsu.nasgorsu.ui.activity.util.ThemeUtils
import org.nasgorsu.nasgorsu.ui.component.ZipFileDetector
import org.nasgorsu.nasgorsu.ui.theme.BackgroundManager
import org.nasgorsu.nasgorsu.ui.theme.CardConfig
import org.nasgorsu.nasgorsu.ui.theme.ThemeConfig
import org.nasgorsu.nasgorsu.ui.util.Shortcut
import org.nasgorsu.nasgorsu.ui.viewmodel.AppProfileViewModel
import org.nasgorsu.nasgorsu.ui.viewmodel.DynamicManagerViewModel
import org.nasgorsu.nasgorsu.ui.viewmodel.ExecuteModuleActionViewModel
import org.nasgorsu.nasgorsu.ui.viewmodel.FlashViewModel
import org.nasgorsu.nasgorsu.ui.viewmodel.HomeViewModel
import org.nasgorsu.nasgorsu.ui.viewmodel.InstallViewModel
import org.nasgorsu.nasgorsu.ui.viewmodel.KernelFlashViewModel
import org.nasgorsu.nasgorsu.ui.viewmodel.MainIntentViewModel
import org.nasgorsu.nasgorsu.ui.viewmodel.ModuleDetailViewModel
import org.nasgorsu.nasgorsu.ui.viewmodel.ModuleRepoViewModel
import org.nasgorsu.nasgorsu.ui.viewmodel.ModuleViewModel
import org.nasgorsu.nasgorsu.ui.viewmodel.RepositorySourcesViewModel
import org.nasgorsu.nasgorsu.ui.viewmodel.ScriptRunViewModel
import org.nasgorsu.nasgorsu.ui.viewmodel.SettingsViewModel
import org.nasgorsu.nasgorsu.ui.viewmodel.SuSFSViewModel
import org.nasgorsu.nasgorsu.ui.viewmodel.SulogViewModel
import org.nasgorsu.nasgorsu.ui.viewmodel.SuperUserViewModel
import org.nasgorsu.nasgorsu.ui.viewmodel.TemplateEditorViewModel
import org.nasgorsu.nasgorsu.ui.viewmodel.TemplateViewModel
import org.nasgorsu.nasgorsu.ui.viewmodel.UmountManagerScreenViewModel
import org.nasgorsu.nasgorsu.ui.webui.MonetColorsProvider
import org.koin.android.ext.koin.androidApplication
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module

val applicationScopeQualifier = named("applicationScope")

val coreModule = module {
    single<CoroutineScope>(applicationScopeQualifier) {
        CoroutineScope(SupervisorJob() + Dispatchers.IO)
    }
    single {
        OkHttpClient.Builder()
            .cache(Cache(File(androidApplication().cacheDir, "okhttp"), 10L * 1024L * 1024L))
            .addInterceptor { chain ->
                chain.proceed(
                    chain.request().newBuilder()
                        .header("User-Agent", "NasgorSU/${BuildConfig.VERSION_CODE}")
                        .header("Accept-Language", Locale.getDefault().toLanguageTag())
                        .build(),
                )
            }
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .writeTimeout(5, TimeUnit.SECONDS)
            .build()
    }
    single {
        val application = androidApplication()
        val iconSize = application.resources.getDimensionPixelSize(android.R.dimen.app_icon_size)
        ImageLoader.Builder(application)
            .components {
                add(AppIconKeyer())
                add(AppIconFetcher.Factory(iconSize, false, application))
            }
            .build()
    }
}

val repositoryModule = module {
    single { KsuCliRepository(androidApplication()) }
    singleOf(::CountRepository)
    singleOf(::InstalledPackageCache)
    singleOf(::AppIconDataSource)
    singleOf(::RootServiceRepository)
    singleOf(::InstalledPackageRepository)
    single {
        SuperUserRepository(
            application = get(),
            cache = get(),
            installedPackageRepository = get(),
            profileRepository = get(),
            applicationScope = get(applicationScopeQualifier),
        )
    }
    single {
        AppSettingsRepository(
            context = androidApplication(),
            applicationScope = get(applicationScopeQualifier),
        )
    }
    singleOf(::StartupRepository)
    single {
        ApplicationInitializationRepository(
            application = get(),
            imageLoader = get(),
            applicationScope = get(applicationScopeQualifier),
            flashRepository = get(),
            ksuCliRepository = get(),
        )
    }
    singleOf(::ManagerUpdateRepository)
    singleOf(::ApplicationControlRepository)
    singleOf(::DownloadRepository)
    single { FlashRepository(get(), get(applicationScopeQualifier), get(), get()) }
    singleOf(::KernelRepository)
    singleOf(::HomeRuntimeRepository)
    singleOf(::HomeStateRepository)
    singleOf(::NetworkStatusRepository)
    singleOf(::NetworkRequestRepository)
    singleOf(::DynamicManagerRepository)
    singleOf(::SulogRepository)
    singleOf(::BugreportRepository)
    singleOf(::UmountRepository)
    singleOf(::ModuleCatalogRepository)
    single { ModuleReleaseRepository(get(), get(applicationScopeQualifier)) }
    singleOf(::ModuleIconRepository)
    single { KernelSuRegistryRepository(get(), get(), get(), get()) }
    singleOf(::RepositorySourceStore)
    singleOf(::ModuleRepository)
    singleOf(::ModulePreferencesRepository)
    singleOf(::ModuleActionRepository)
    single { ScriptRepository(androidApplication(), get(), get(applicationScopeQualifier)) }
    singleOf(::WebResourceRepository)
    singleOf(::WebUiRepository)
    singleOf(::ModuleFileRepository)
    singleOf(::ProfileRepository)
    singleOf(::ProfileTemplateRepository)
    singleOf(::SuSFSConfigHelper)
    singleOf(::SuSFSRepository)
    singleOf(::MonetCompatColorSource)
    singleOf(::ThemeRepository)
    single {
        val themeRepository = get<ThemeRepository>()
        ThemeConfig(themeRepository::defaultSeedColor)
    }
    singleOf(::CardConfig)
    singleOf(::BackgroundManager)
    singleOf(::ThemeUtils)
    singleOf(::LocaleHelper)
    singleOf(::LocaleRepository)
    singleOf(::SettingsPlatformRepository)
    singleOf(::ShortcutRepository)
    singleOf(::Shortcut)
    singleOf(::MonetColorsProvider)
    singleOf(::ZipFileDetector)
    single { HanziToPinyin.create() } bind TextTransliterator::class
}

val useCaseModule = module {
    factoryOf(::InitializeApplicationUseCase)
    factoryOf(::GetHomeBasicInfoUseCase)
    factoryOf(::IsNetworkAvailableUseCase)
    factoryOf(::LoadSettingsPlatformUseCase)
    factoryOf(::UpdateAppearanceUseCase)
    factoryOf(::UpdatePlatformSettingUseCase)
    factoryOf(::GetPlatformFeatureStatusUseCase)
    factoryOf(::IsSoftRebootPreferredUseCase)
    factoryOf(::CheckManagerUpdateUseCase)
    factoryOf(::EnsureManagerInstalledUseCase)
    factoryOf(::RebootUseCase)
    factoryOf(::EnqueueDownloadUseCase)
    factoryOf(::EnqueueManagerUpdateUseCase)
    factoryOf(::ObserveDownloadUseCase)
    factoryOf(::ObserveAssetDownloadUseCase)
    factoryOf(::GetKernelStatusUseCase)
    factoryOf(::GetInstallEnvironmentUseCase)
    factoryOf(::ExecuteFlashOperationUseCase)
    factoryOf(::CheckFlashModuleMountUseCase)
    factoryOf(::GetManagerRuntimeInfoUseCase)
    factoryOf(::GetKernelFeatureSettingsUseCase)
    factoryOf(::SetSuEnabledUseCase)
    factoryOf(::SetKernelUmountEnabledUseCase)
    factoryOf(::SetShellSuAdbOnlyEnabledUseCase)
    factoryOf(::ConfigureSuLogUseCase)
    factoryOf(::SetSelinuxHideEnabledUseCase)
    factoryOf(::SetDefaultUmountModulesUseCase)
    factoryOf(::IsLateLoadModeUseCase)
    factoryOf(::GetAppProfileUseCase)
    factoryOf(::SetAppProfileUseCase)
    factoryOf(::GetAppSepolicyUseCase)
    factoryOf(::SetAppSepolicyUseCase)
    factoryOf(::ControlAppUseCase)
    factoryOf(::ValidateSepolicyUseCase)
    factoryOf(::GetDefaultUmountModulesUseCase)
    factoryOf(::GetSuSFSStatusUseCase)
    factoryOf(::SuSFSConfigUseCase)
    factoryOf(::ApplyLanguageUseCase)
    factoryOf(::IsSystemLanguageSettingsUseCase)
    factoryOf(::LaunchSystemLanguageSettingsUseCase)
    factoryOf(::GenerateBugreportUseCase)
    factoryOf(::ObserveStartupStateUseCase)
    factoryOf(::GetSuperUserAppGroupUseCase)
    factoryOf(::ObserveCatalogModulesUseCase)
    factoryOf(::ObserveModuleCatalogRefreshingUseCase)
    factoryOf(::RefreshModuleCatalogUseCase)
    factoryOf(::GetCatalogModuleUseCase)
    factoryOf(::IsCatalogModuleCurrentUseCase)
    factoryOf(::GetModuleReadmeUseCase)
    factoryOf(::GetModuleReleaseDetailsUseCase)
    factoryOf(::LoadModuleIconUseCase)
    factoryOf(::ResolveModuleUpdateUseCase)
    factoryOf(::GetModuleUpdateChangelogUseCase)
    factoryOf(::ObserveRepositorySourcesUseCase)
    factoryOf(::AddModuleRepositoryUseCase)
    factoryOf(::RenameModuleRepositoryUseCase)
    factoryOf(::RemoveModuleRepositoryUseCase)
    factoryOf(::ObserveProfileTemplatesUseCase)
    factoryOf(::ObserveProfileTemplateRefreshingUseCase)
    factoryOf(::ObserveProfileTemplateOfflineUseCase)
    factoryOf(::RefreshProfileTemplatesUseCase)
    factoryOf(::GetProfileTemplateUseCase)
    factoryOf(::SaveProfileTemplateUseCase)
    factoryOf(::DeleteProfileTemplateUseCase)
    factoryOf(::ImportProfileTemplatesUseCase)
    factoryOf(::ExportProfileTemplatesUseCase)
    factoryOf(::GetBooleanPreferenceUseCase)
    factoryOf(::SetBooleanPreferenceUseCase)
    factoryOf(::GetStringPreferenceUseCase)
    factoryOf(::SetStringPreferenceUseCase)
    factoryOf(::GetStringSetPreferenceUseCase)
    factoryOf(::SetStringSetPreferenceUseCase)
    factoryOf(::ObserveDynamicManagerStateUseCase)
    factoryOf(::RefreshDynamicManagerUseCase)
    factoryOf(::SelectDynamicManagerUseCase)
    factoryOf(::SetManualDynamicManagerUseCase)
    factoryOf(::ClearDynamicManagerUseCase)
    factoryOf(::ObserveSulogStateUseCase)
    factoryOf(::RefreshSulogUseCase)
    factoryOf(::EnableSulogUseCase)
    factoryOf(::CleanSulogUseCase)
    factoryOf(::ObserveUmountStateUseCase)
    factoryOf(::RefreshUmountPathsUseCase)
    factoryOf(::AddUmountPathUseCase)
    factoryOf(::RemoveUmountPathUseCase)
    factoryOf(::ObserveKernelFlashUseCase)
    factoryOf(::StartKernelFlashUseCase)
    factoryOf(::RemovePreferenceUseCase)
    factoryOf(::ObserveSuperUserStateUseCase)
    factoryOf(::RefreshSuperUsersUseCase)
    factoryOf(::BackupAllowlistUseCase)
    factoryOf(::ImportAllowlistUseCase)
    factoryOf(::FetchRemoteTextUseCase)
    factoryOf(::IsModuleUriAccessibleUseCase)
    factoryOf(::TakeModuleUriPermissionUseCase)
    factoryOf(::ExtractModuleNameUseCase)
    factoryOf(::ExtractModuleIdUseCase)
    factoryOf(::ObserveInstalledModulesUseCase)
    factoryOf(::RefreshInstalledModulesUseCase)
    factoryOf(::CalculateInstalledModuleSizeUseCase)
    factoryOf(::UpdateCachedModuleEnabledUseCase)
    factoryOf(::ExecuteModuleActionUseCase)
    factoryOf(::PeekOneshotScriptUseCase)
    factoryOf(::PrepareScriptUseCase)
    factoryOf(::ReleaseScriptUseCase)
    factoryOf(::RunScriptUseCase)
    factoryOf(::GetLastScriptRunUseCase)
    factoryOf(::SaveModuleActionLogUseCase)
    factoryOf(::SetModuleEnabledUseCase)
    factoryOf(::SetModuleRemovedUseCase)
    factoryOf(::TransliterateTextUseCase)
}

val viewModelModule = module {
    viewModel { parameters -> ScriptRunViewModel(parameters[0], get(), get(), get(), get(), get()) }
    viewModel { parameters ->
        AppProfileViewModel(
            uid = parameters[0],
            packageName = parameters[1],
            getAppGroup = get(),
            getProfile = get(),
            getDefaultUmountModules = get(),
            setProfile = get(),
            getSepolicy = get(),
            setSepolicy = get(),
            controlApp = get(),
            validateSepolicy = get(),
        )
    }
    viewModelOf(::HomeViewModel)
    viewModelOf(::InstallViewModel)
    viewModelOf(::MainIntentViewModel)
    viewModelOf(::KernelFlashViewModel)
    viewModelOf(::SettingsViewModel)
    viewModelOf(::ModuleViewModel)
    viewModelOf(::SuperUserViewModel)
    viewModelOf(::SuSFSViewModel)
    viewModel { parameters -> ModuleRepoViewModel(get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), parameters.getOrNull<String>()) }
    viewModel { parameters -> ModuleDetailViewModel(parameters[0], parameters[1], get(), get(), get(), get(), get(), get(), get()) }
    viewModelOf(::RepositorySourcesViewModel)
    viewModelOf(::TemplateViewModel)
    viewModel { parameters ->
        TemplateEditorViewModel(
            templateId = parameters[0],
            readOnly = parameters[1],
            isCreation = parameters[2],
            getTemplate = get(),
            saveTemplate = get(),
            deleteTemplate = get(),
        )
    }
    viewModelOf(::SulogViewModel)
    viewModelOf(::DynamicManagerViewModel)
    viewModelOf(::FlashViewModel)
    viewModelOf(::UmountManagerScreenViewModel)
    viewModel { parameters ->
        ExecuteModuleActionViewModel(
            moduleId = parameters[0],
            executeModuleAction = get(),
            saveModuleActionLog = get(),
        )
    }
}

val appModules = listOf(coreModule, repositoryModule, useCaseModule, viewModelModule)
