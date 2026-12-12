package com.tugasku.app.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.tugasku.app.TugasKuApp
import com.tugasku.app.ui.courses.CoursesViewModel
import com.tugasku.app.ui.history.HistoryViewModel
import com.tugasku.app.ui.schedule.KrsImportViewModel
import com.tugasku.app.ui.schedule.ScheduleEditViewModel
import com.tugasku.app.ui.schedule.ScheduleViewModel
import com.tugasku.app.ui.settings.SettingsViewModel
import com.tugasku.app.ui.tasks.TaskDetailViewModel
import com.tugasku.app.ui.tasks.TaskEditViewModel
import com.tugasku.app.ui.tasks.TaskListViewModel
import com.tugasku.app.ui.update.UpdateViewModel

object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer { TaskListViewModel(app().repository, app().settings) }
        initializer {
            TaskEditViewModel(createSavedStateHandle(), app().repository, app().settings)
        }
        initializer { TaskDetailViewModel(createSavedStateHandle(), app().repository) }
        initializer { CoursesViewModel(app().repository) }
        initializer { ScheduleViewModel(app().repository) }
        initializer {
            ScheduleEditViewModel(createSavedStateHandle(), app().repository, app().settings)
        }
        initializer { KrsImportViewModel(app(), app().repository) }
        initializer { HistoryViewModel(app().repository) }
        initializer {
            SettingsViewModel(app().settings, app().repository, app().dailySummaryScheduler)
        }
        initializer { UpdateViewModel(app(), app().updateChecker, app().updateClient) }
    }
}

private fun CreationExtras.app(): TugasKuApp =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as TugasKuApp
