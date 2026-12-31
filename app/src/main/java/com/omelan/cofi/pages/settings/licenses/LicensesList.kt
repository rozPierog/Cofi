package com.omelan.cofi.pages.settings.licenses

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.omelan.cofi.R
import com.omelan.cofi.components.PiPAwareAppBar
import com.omelan.cofi.components.createAppBarBehavior
import com.omelan.cofi.share.utils.parseJsonToDependencyList
import com.omelan.cofi.utils.getDefaultPadding

@Composable
fun LicensesList(goBack: () -> Unit) {
    val context = LocalContext.current
    val appBarBehavior = createAppBarBehavior()

    val dependencyList =
        context.assets
            .open("open_source_licenses.json")
            .bufferedReader()
            .use {
                it.readText()
            }.parseJsonToDependencyList()
    Scaffold(
        topBar = {
            PiPAwareAppBar(
                title = {
                    Text(
                        text = stringResource(id = R.string.settings_licenses_title),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = goBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = null,
                        )
                    }
                },
                scrollBehavior = appBarBehavior,
            )
        },
    ) {
        LazyColumn(
            modifier =
                Modifier
                    .nestedScroll(appBarBehavior.nestedScrollConnection)
                    .fillMaxSize(),
            contentPadding =
                getDefaultPadding(
                    paddingValues = it,
                    additionalStartPadding = 0.dp,
                    additionalEndPadding = 0.dp,
                ),
        ) {
            items(
                dependencyList,
                key = { dependency ->
                    "${dependency.project} @${dependency.version}"
                },
                contentType = { "dependency" },
            ) { dependency ->
                DependencyItem(dependency)
            }
        }
    }
}
