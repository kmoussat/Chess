package puech.moussat.netchess.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import puech.moussat.netchess.Achievement
import puech.moussat.netchess.Achievements
import puech.moussat.netchess.GameViewModel
import puech.moussat.netchess.R
import puech.moussat.netchess.Str

private val Gold = Color(0xFFFFB300)
private val FlameOrange = Color(0xFFFF7043)

@Composable
fun AchievementsScreen(vm: GameViewModel) {
    val theme = Themes.resolve(vm.look)
    BackHandler { vm.openMenu() }
    val sv = vm.statsView()
    val unlocked = Achievements.all.count { vm.isUnlocked(it.id) }
    ScreenScaffold(vm, theme) {
        TopBar(Str.t(R.string.ach_screen_title), Str.t(R.string.ach_unlocked_of, unlocked, Achievements.all.size), vm::openMenu)
        AdaptiveGrid {
            fullItem { StreakCard(vm) }
            for ((group, list) in Achievements.all.groupBy { it.group }) {
                fullItem("g-$group") { Text(group, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp)) }
                gridItems(list, key = { it.id }) { a -> AchievementRow(a, vm.isUnlocked(a.id), a.value(sv)) }
            }
        }
    }
}

@Composable
private fun StreakCard(vm: GameViewModel) {
    val streak = vm.currentStreak()
    val days = vm.last14Days()
    val done = vm.dailySolvedToday()
    val best = vm.stat("streak.best") ?: 0
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.primaryContainer).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(56.dp).clip(CircleShape).background(FlameOrange.copy(alpha = if (streak > 0) 0.25f else 0.1f)), contentAlignment = Alignment.Center) {
                ChessIcon(IconKind.FLAME, if (streak > 0) FlameOrange else MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.35f), 36.dp)
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(Str.plural(R.plurals.ach_streak_days, streak), fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                Text(Str.t(R.string.ach_daily_streak), fontSize = 13.sp, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f))
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(Str.t(R.string.ach_best), fontSize = 11.sp, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                Text("$best", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            days.forEachIndexed { i, solved ->
                val isToday = i == days.lastIndex
                Box(
                    Modifier.size(if (isToday) 18.dp else 14.dp).clip(CircleShape)
                        .background(if (solved) FlameOrange else MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.15f)),
                )
            }
        }
        Text(
            Str.t(if (done) R.string.ach_streak_done else if (streak > 0) R.string.ach_streak_extend else R.string.ach_streak_start),
            fontSize = 13.sp, color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
    }
}

@Composable
private fun AchievementRow(a: Achievement, unlocked: Boolean, value: Int) {
    val v = value.coerceAtMost(a.target)
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(48.dp).clip(CircleShape).background(if (unlocked) Gold.copy(alpha = 0.28f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
            contentAlignment = Alignment.Center,
        ) {
            ChessIcon(a.icon, if (unlocked) Gold else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f), 28.dp)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f).alpha(if (unlocked) 1f else 0.85f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(a.title, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
            Text(a.description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (!unlocked && a.target > 1) {
                LinearProgressIndicator(progress = { v.toFloat() / a.target }, modifier = Modifier.fillMaxWidth().padding(top = 4.dp))
                Text("$v / ${a.target}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (unlocked) ChessIcon(IconKind.CHECK, Gold, 24.dp)
    }
}

/** A banner that slides in from the top whenever an achievement is unlocked, one at a time. */
@Composable
fun AchievementBanner(vm: GameViewModel, modifier: Modifier = Modifier) {
    val id = vm.unlockQueue.firstOrNull()
    val a = id?.let { Achievements.byId(it) }
    LaunchedEffect(id) {
        if (id != null) {
            delay(3600)
            vm.dismissUnlock()
        }
    }
    Box(modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.safeDrawing).padding(horizontal = 16.dp, vertical = 8.dp), contentAlignment = Alignment.TopCenter) {
        AnimatedVisibility(
            visible = a != null,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut(),
        ) {
            if (a != null) Row(
                Modifier.widthIn(max = 420.dp).fillMaxWidth().shadow(12.dp, RoundedCornerShape(20.dp)).clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.inverseSurface).padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(44.dp).clip(CircleShape).background(Gold.copy(alpha = 0.3f)), contentAlignment = Alignment.Center) {
                    ChessIcon(a.icon, Gold, 26.dp)
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(Str.t(R.string.ach_unlocked_banner), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Gold)
                    Text(a.title, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.inverseOnSurface)
                    Text(a.description, fontSize = 12.sp, color = MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.8f))
                }
            }
        }
    }
}
