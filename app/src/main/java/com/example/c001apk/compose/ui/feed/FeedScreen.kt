package com.example.c001apk.compose.ui.feed

import android.app.Activity.RESULT_OK
import android.content.Intent
import android.os.Parcelable
import android.os.Build.VERSION.SDK_INT
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.layout.onGloballyPositioned
import kotlin.coroutines.cancellation.CancellationException
import androidx.compose.animation.core.Spring.StiffnessLow
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.filled.Close
import com.example.c001apk.compose.ui.component.design.DropdownMenu
import com.example.c001apk.compose.ui.component.design.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBarDefaults
import com.example.c001apk.compose.ui.component.design.CircularProgressIndicator
import com.example.c001apk.compose.ui.component.design.FloatingActionButton
import com.example.c001apk.compose.ui.component.design.HorizontalDivider
import com.example.c001apk.compose.ui.component.design.Icon
import com.example.c001apk.compose.ui.component.design.IconButton
import com.example.c001apk.compose.ui.component.design.ModalBottomSheet
import com.example.c001apk.compose.ui.component.design.Scaffold
import com.example.c001apk.compose.ui.component.design.Text
import com.example.c001apk.compose.ui.component.design.TopAppBar
import com.example.c001apk.compose.ui.component.design.RefreshContainer
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.core.app.ActivityOptionsCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.c001apk.compose.R
import com.example.c001apk.compose.constant.Constants.EMPTY_STRING
import com.example.c001apk.compose.logic.model.HomeFeedResponse
import com.example.c001apk.compose.logic.providable.LocalDragHandoffToParent
import com.example.c001apk.compose.logic.state.LoadingState
import com.example.c001apk.compose.ui.base.LikeType
import com.example.c001apk.compose.ui.component.ArticleItem
import com.example.c001apk.compose.ui.component.BackButton
import com.example.c001apk.compose.ui.component.FooterCard
import com.example.c001apk.compose.ui.component.ItemCard
import com.example.c001apk.compose.ui.component.cards.FeedCard
import com.example.c001apk.compose.ui.component.cards.FeedHeader
import com.example.c001apk.compose.ui.component.cards.FeedReplyCard
import com.example.c001apk.compose.ui.component.cards.buildReplyAvatarMap
import com.example.c001apk.compose.ui.component.cards.FeedReplySortCard
import com.example.c001apk.compose.ui.component.cards.LoadingCard
import com.example.c001apk.compose.ui.component.rememberHapticClick
import com.example.c001apk.compose.ui.collection.FeedCollectionViewModel
import com.example.c001apk.compose.ui.collection.FeedCollectionSheet
import com.example.c001apk.compose.ui.feed.reply.ReplyActivity
import com.example.c001apk.compose.util.CookieUtil.isLogin
import com.example.c001apk.compose.util.ReportType
import com.example.c001apk.compose.util.ShareType
import com.example.c001apk.compose.util.Utils.richToString
import com.example.c001apk.compose.util.copyText
import com.example.c001apk.compose.util.getAllLinkAndText
import com.example.c001apk.compose.util.getShareText
import com.example.c001apk.compose.util.isScrollingUp
import com.example.c001apk.compose.util.makeToast
import com.example.c001apk.compose.util.noRippleClickable
import com.example.c001apk.compose.util.shareText
import kotlinx.coroutines.launch
import com.example.c001apk.compose.ui.component.MoreMenuButton
import com.example.c001apk.compose.ui.theme.isMiuix
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import kotlinx.coroutines.flow.first

/**
 * Created by bggRGjQaUbCoE on 2024/6/4
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun FeedScreen(
    modifier: Modifier = Modifier,
    isCompat: Boolean = true,
    onBackClick: () -> Unit,
    id: String,
    isViewReply: Boolean,
    onViewUser: (String) -> Unit,
    onViewFeed: (String, Boolean) -> Unit,
    onOpenLink: (String, String?) -> Unit,
    onCopyText: (String?) -> Unit,
    onReport: (String, ReportType) -> Unit,
) {

    val viewModel =
        hiltViewModel<FeedViewModel, FeedViewModel.ViewModelFactory>(key = if (isCompat) id else "KEY") { factory ->
            factory.create(id, isViewReply)
        }


    val context = LocalContext.current
    val prefs = com.example.c001apk.compose.logic.providable.LocalUserPreferences.current
    val miuix = isMiuix()
    val blur = com.example.c001apk.compose.ui.component.design.isMiuixBlurEnabled()
    val layoutDirection = LocalLayoutDirection.current
    val lazyListState = rememberLazyListState()
    val articleList = remember(viewModel.feedState) { viewModel.articleList }
    val feedData = (viewModel.feedState as? LoadingState.Success)?.response
    // ArticleItem 始终包含作者、底部信息和关联行三个条目。
    val commentStartIndex = if (articleList.isNullOrEmpty()) (if (miuix) 2 else 1) else articleList.size + 3 +
        (if (!feedData?.messageCover.isNullOrEmpty()) 1 else 0) +
        (if (!feedData?.title.isNullOrEmpty()) 1 else 0)
    var dropdownMenuExpanded by remember { mutableStateOf(false) }
    val collectionViewModel = hiltViewModel<FeedCollectionViewModel, FeedCollectionViewModel.Factory>(key = "collection:$id") {
        it.create(id)
    }
    var showCollectionSheet by rememberSaveable(id) { mutableStateOf(false) }
    LaunchedEffect(collectionViewModel, collectionViewModel.state.saved) {
        if (collectionViewModel.state.saved) {
            viewModel.isCloudFav = collectionViewModel.state.selectedIds.isNotEmpty()
            showCollectionSheet = false
            collectionViewModel.consumeSaved()
            context.makeToast("云端收藏已更新")
        }
    }
    FeedCollectionSheet(
        show = showCollectionSheet,
        state = collectionViewModel.state,
        onDismiss = { showCollectionSheet = false },
        onRetry = collectionViewModel::load,
        onToggle = collectionViewModel::toggle,
        onSave = collectionViewModel::save,
        onCreate = collectionViewModel::createAndSave,
    )
    LaunchedEffect(collectionViewModel, showCollectionSheet) {
        if (showCollectionSheet && !collectionViewModel.state.loaded) collectionViewModel.load()
    }

    val scope = rememberCoroutineScope()
    val bottomSheetState = rememberModalBottomSheetState(true)
    var openBottomSheet by rememberSaveable(id) { mutableStateOf(false) }
    val replyListState = rememberLazyListState()
    var viewReply by remember { mutableStateOf(false) }
    var selected by rememberSaveable { mutableIntStateOf(0) }
    var refreshingSort by rememberSaveable(id) { mutableStateOf(false) }
    val showSortRefresh = miuix && refreshingSort && viewModel.isRefreshing
    LaunchedEffect(viewModel.isRefreshing, refreshingSort) {
        if (!viewModel.isRefreshing) refreshingSort = false
    }
    val shouldShowSortCard by remember(commentStartIndex) {
        derivedStateOf {
            val visible = lazyListState.layoutInfo.visibleItemsInfo
            val sortItem = visible.firstOrNull { it.key == "sort" }
            when {
                // LazyListItemInfo.offset is relative to beforeContentPadding (the bottom of TopAppBar),
                // so offset == 0 is the exact pixel where the sort bar docks cleanly beneath the TopAppBar.
                sortItem != null -> sortItem.offset <= 0
                visible.isEmpty() -> false
                visible.any { it.key == "header" || it.key == "feed" || it.key == "feedState" } -> false
                else -> lazyListState.firstVisibleItemIndex > commentStartIndex
            }
        }
    }
    val hasFeedSuccess = viewModel.feedState is LoadingState.Success
    var pendingInitialReplyJump by remember(id) { mutableStateOf(isViewReply) }
    var suppressTopCardFade by remember(id) { mutableStateOf(isViewReply) }
    val pinSortInTopBar = miuix && hasFeedSuccess && (shouldShowSortCard || pendingInitialReplyJump)
    val shouldShowTopCard by remember {
        derivedStateOf { lazyListState.firstVisibleItemIndex > 0 }
    }
    val effectiveShowTopCard = shouldShowTopCard || (pendingInitialReplyJump && hasFeedSuccess)
    LaunchedEffect(shouldShowTopCard, pendingInitialReplyJump) {
        if (!pendingInitialReplyJump && !shouldShowTopCard) {
            suppressTopCardFade = false
        }
    }

    fun onShowTotalReply(id: String, uid: String, frid: String?) {
        openBottomSheet = true
        viewModel.replyId = id
        viewModel.replyUid = uid
        viewModel.frid = frid
        viewModel.resetReplyState()
        viewModel.fetchTotalReply()
        scope.launch { replyListState.scrollToItem(0) }
    }

    fun setReplyType(index: Int) {
        selected = index
        viewModel.listType = when (index) {
            0 -> "lastupdate_desc"
            1 -> "dateline_desc"
            2 -> "popular"
            else -> EMPTY_STRING
        }
        viewModel.fromFeedAuthor = if (index == 3) 1 else 0
    }

    LaunchedEffect(id) {
        if (id != viewModel.id) {
            viewReply = false
            pendingInitialReplyJump = isViewReply
            suppressTopCardFade = isViewReply
            setReplyType(0)
            viewModel.refresh(id, isViewReply)
        }
    }

    val replyLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result: ActivityResult ->
            if (result.resultCode == RESULT_OK) {
                val data = result.data?.getParcelableExtraCompat<HomeFeedResponse.Data>("response_data")
                data?.let {
                    viewModel.updateReply(it)
                    context.makeToast("回复成功")
                    if (viewModel.replyType == "feed" && shouldShowSortCard) {
                        viewModel.isViewReply = true
                    }
                }
            }
        }

    fun launchReply() {
        val intent = Intent(context, ReplyActivity::class.java)
        intent.putExtra("type", viewModel.replyType)
        intent.putExtra("rid", viewModel.replyId)
        intent.putExtra("username", viewModel.replyName)
        intent.putExtra("avatar", viewModel.replyAvatar)
        val options = ActivityOptionsCompat.makeCustomAnimation(
            context, R.anim.anim_bottom_sheet_slide_up, R.anim.anim_bottom_sheet_slide_down
        )
        replyLauncher.launch(intent, options)
    }

    val onSelectReplySort: (Int) -> Unit = { index ->
        if (!viewModel.isRefreshing && !viewModel.isLoadMore) {
            if (viewModel.isVoteFeed) {
                val options = feedData?.vote?.options.orEmpty()
                val nextOptionId = if (index <= 0) null else options.getOrNull(index - 1)?.id
                selected = index
                refreshingSort = miuix
                if (shouldShowSortCard) viewModel.isViewReply = true
                viewModel.selectVoteOptionFilter(nextOptionId)
            } else {
                setReplyType(index)
                refreshingSort = miuix
                if (shouldShowSortCard) viewModel.isViewReply = true
                viewModel.refresh()
            }
        }
    }

    val commentHeader: @Composable (Boolean) -> Unit = { mergedInTopBar ->
        val vote = feedData?.vote
        val isPkVote = viewModel.isVoteFeed &&
            vote?.type == com.example.c001apk.compose.util.VoteUtils.VOTE_TYPE_PK &&
            (vote.options?.size ?: 0) >= 2
        val headerTabs = when {
            isPkVote -> listOf(
                "全部",
                vote?.options?.getOrNull(0)?.title.orEmpty().ifBlank { "正方" },
                vote?.options?.getOrNull(1)?.title.orEmpty().ifBlank { "反方" },
            )
            viewModel.isVoteFeed -> listOf("全部")
            else -> listOf("默认", "最新", "热门", "楼主")
        }
        val activeSelected = if (isPkVote) {
            val idx = vote?.options?.indexOfFirst { it.id == viewModel.voteOptionExtraKey } ?: -1
            if (idx in 0..1) idx + 1 else 0
        } else {
            selected
        }
        FeedReplySortCard(
            replyCount = viewModel.replyCount,
            selected = activeSelected,
            mergedInTopBar = mergedInTopBar,
            isRefreshing = showSortRefresh,
            title = if (viewModel.isVoteFeed) "观点" else "评论",
            countSuffix = if (viewModel.isVoteFeed) "条观点" else "回复",
            tabs = headerTabs,
            updateSortReply = onSelectReplySort,
        )
    }

    Box(modifier = modifier.fillMaxSize()) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                pinnedBottomContent = if (miuix && hasFeedSuccess) ({
                    commentHeader(true)
                }) else null,
                showPinnedBottom = pinSortInTopBar,
                snapBand = suppressTopCardFade,
                navigationIcon = {
                    BackButton(
                        onBackClick = onBackClick,
                    )
                },
                title = {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp, max = 64.dp)
                            .noRippleClickable {
                                scope.launch {
                                    if (shouldShowSortCard || viewReply) {
                                        viewReply = false
                                        lazyListState.scrollToItem(0)
                                    } else {
                                        viewReply = true
                                        viewModel.isViewReply = true
                                    }
                                }
                            },
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        AnimatedVisibility(
                            visible = !effectiveShowTopCard,
                            enter = fadeIn(animationSpec = spring(stiffness = StiffnessLow)),
                            exit = if (suppressTopCardFade) ExitTransition.None
                                else fadeOut(animationSpec = spring(stiffness = StiffnessLow))
                        ) {
                            Text(text = viewModel.feedTypeName)
                        }
                    }
                    if (viewModel.feedState is LoadingState.Success) {
                        AnimatedVisibility(
                            visible = effectiveShowTopCard,
                            enter = if (suppressTopCardFade) EnterTransition.None
                                else fadeIn(animationSpec = spring(stiffness = StiffnessLow)),
                            exit = fadeOut(animationSpec = spring(stiffness = StiffnessLow))
                        ) {
                            FeedHeader(
                                data = (viewModel.feedState as LoadingState.Success).response,
                                onViewUser = onViewUser,
                                isFeedContent = true,
                                onReport = onReport,
                                isFeedTop = true,
                                onBlockUser = {},
                            )
                        }
                    }
                },
                actions = {
                    if (viewModel.feedState is LoadingState.Success) {
                        val feed = (viewModel.feedState as LoadingState.Success).response
                        if (miuix) {
                            androidx.compose.foundation.layout.Row(
                                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                FeedExportButton(feed)
                                com.example.c001apk.compose.ui.component.design.MiuixActionMenuButton(
                                    contentDescription = "动态操作",
                                    inTopBar = true,
                                    actions = buildList {
                                        if (isLogin && !prefs.showFeedReplyFab) {
                                            add(com.example.c001apk.compose.ui.component.design.MenuAction(
                                                "回复动态", com.example.c001apk.compose.ui.component.design.MiuixSymbols.Reply
                                            ) {
                                                viewModel.replyId = viewModel.id
                                                viewModel.replyUid = viewModel.feedUid
                                                viewModel.replyName = viewModel.feedUsername
                                                viewModel.replyAvatar = viewModel.feedAvatar
                                                viewModel.replyType = "feed"
                                                launchReply()
                                            })
                                        }
                                        add(com.example.c001apk.compose.ui.component.design.MenuAction(
                                            if (viewModel.isCloudFav) "管理云端收藏" else "收藏到云端",
                                            com.example.c001apk.compose.ui.component.design.MiuixSymbols.Favorites,
                                            enabled = isLogin,
                                        ) {
                                            collectionViewModel.load()
                                            showCollectionSheet = true
                                        })
                                        add(com.example.c001apk.compose.ui.component.design.MenuAction(
                                            if (viewModel.isFav) "取消本地收藏" else "本地收藏",
                                            com.example.c001apk.compose.ui.component.design.MiuixSymbols.Folder,
                                        ) { viewModel.onFav() })
                                        add(com.example.c001apk.compose.ui.component.design.MenuAction(
                                            "复制链接",
                                            com.example.c001apk.compose.ui.component.design.MiuixSymbols.Copy,
                                            dividerBefore = true,
                                        ) { context.copyText(getShareText(ShareType.FEED, id)) })
                                        add(com.example.c001apk.compose.ui.component.design.MenuAction(
                                            "分享", com.example.c001apk.compose.ui.component.design.MiuixSymbols.Share
                                        ) { context.shareText(getShareText(ShareType.FEED, id)) })
                                        add(com.example.c001apk.compose.ui.component.design.MenuAction(
                                            if (viewModel.isBlocked) context.getString(R.string.menu_unblock) else "拉黑",
                                            com.example.c001apk.compose.ui.component.design.MiuixSymbols.Blocklist,
                                            dividerBefore = true,
                                        ) { viewModel.blockUser() })
                                        if (isLogin) {
                                            add(com.example.c001apk.compose.ui.component.design.MenuAction(
                                                context.getString(R.string.menu_report),
                                                com.example.c001apk.compose.ui.component.design.MiuixSymbols.Report,
                                            ) { onReport(id, ReportType.FEED) })
                                        }
                                    },
                                )
                            }
                        } else {
                            FeedExportButton(feed)
                            Box(Modifier.wrapContentSize(Alignment.TopEnd)) {
                                MoreMenuButton { dropdownMenuExpanded = true }
                                DropdownMenu(
                                    expanded = dropdownMenuExpanded,
                                    onDismissRequest = { dropdownMenuExpanded = false }
                                ) {
                                    if (isLogin && !prefs.showFeedReplyFab) {
                                        DropdownMenuItem(
                                            text = { Text("回复动态") },
                                            onClick = {
                                                dropdownMenuExpanded = false
                                                viewModel.replyId = viewModel.id
                                                viewModel.replyUid = viewModel.feedUid
                                                viewModel.replyName = viewModel.feedUsername
                                                viewModel.replyAvatar = viewModel.feedAvatar
                                                viewModel.replyType = "feed"
                                                launchReply()
                                            }
                                        )
                                    }
                                    DropdownMenuItem(
                                        text = { Text(if (viewModel.isCloudFav) "管理云端收藏" else "收藏到云端") },
                                        enabled = isLogin,
                                        onClick = {
                                            dropdownMenuExpanded = false
                                            collectionViewModel.load()
                                            showCollectionSheet = true
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text(if (viewModel.isFav) "取消本地收藏" else "本地收藏") },
                                        onClick = {
                                            dropdownMenuExpanded = false
                                            viewModel.onFav()
                                        }
                                    )
                                    HorizontalDivider()
                                    DropdownMenuItem(
                                        text = { Text("复制链接") },
                                        onClick = {
                                            dropdownMenuExpanded = false
                                            context.copyText(getShareText(ShareType.FEED, id))
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("分享") },
                                        onClick = {
                                            dropdownMenuExpanded = false
                                            context.shareText(getShareText(ShareType.FEED, id))
                                        }
                                    )
                                    HorizontalDivider()
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                if (viewModel.isBlocked) {
                                                    stringResource(id = R.string.menu_unblock)
                                                } else {
                                                    "拉黑"
                                                }
                                            )
                                        },
                                        onClick = {
                                            dropdownMenuExpanded = false
                                            viewModel.blockUser()
                                        }
                                    )
                                    if (isLogin) {
                                        DropdownMenuItem(
                                            text = { Text(stringResource(id = R.string.menu_report)) },
                                            onClick = {
                                                dropdownMenuExpanded = false
                                                onReport(id, ReportType.FEED)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            if (isLogin && prefs.showFeedReplyFab && viewModel.feedState is LoadingState.Success && !pendingInitialReplyJump) {
                AnimatedVisibility(
                    visible = lazyListState.isScrollingUp(),
                    enter = slideInVertically { it * 2 },
                    exit = slideOutVertically { it * 2 }
                ) {
                    FloatingActionButton(
                        onClick = rememberHapticClick {
                            viewModel.replyId = viewModel.id
                            viewModel.replyUid = viewModel.feedUid
                            viewModel.replyName = viewModel.feedUsername
                            viewModel.replyAvatar = viewModel.feedAvatar
                            viewModel.replyType = "feed"
                            launchReply()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Reply,
                            contentDescription = null
                        )
                    }
                }
            }
        },
    ) { paddingValues ->
        com.example.c001apk.compose.ui.component.design.ReportHeaderScroll(lazyListState.canScrollBackward)
        val overlayTop = miuix
        // Keep LazyColumn's top contentPadding strictly constant (statusBar + 64.dp) in Miuix mode
        // so docking/undocking the pinned sort bar in TopAppBar never feeds back into scroll offsets.
        val effectiveTopPadding = if (overlayTop) {
            TopAppBarDefaults.windowInsets.asPaddingValues().calculateTopPadding() + 64.dp
        } else {
            paddingValues.calculateTopPadding()
        }
        LaunchedEffect(id, viewModel.feedState, viewModel.loadingState, viewModel.isViewReply, commentStartIndex) {
            if (viewModel.isViewReply && viewModel.feedState is LoadingState.Success) {
                if (pendingInitialReplyJump && viewModel.loadingState is LoadingState.Loading) {
                    return@LaunchedEffect
                }
                if (pendingInitialReplyJump) {
                    withFrameNanos { }
                }
                snapshotFlow { lazyListState.layoutInfo.totalItemsCount }.first { it > commentStartIndex }
                lazyListState.scrollToItem(commentStartIndex)
                withFrameNanos { }
                val layout = lazyListState.layoutInfo
                layout.visibleItemsInfo.firstOrNull { it.key == "sort" }?.let { header ->
                    if (header.offset != 0) {
                        lazyListState.scrollBy(header.offset.toFloat())
                        withFrameNanos { }
                    }
                }
                pendingInitialReplyJump = false
                viewModel.isViewReply = false
            } else if (viewModel.feedState is LoadingState.Error || viewModel.feedState is LoadingState.Empty) {
                pendingInitialReplyJump = false
            }
        }

        RefreshContainer(
            indicatorTopInset = if (overlayTop) effectiveTopPadding else 0.dp,
            modifier = Modifier.padding(
                top = if (overlayTop) 0.dp else effectiveTopPadding,
                end = paddingValues.calculateEndPadding(layoutDirection),
                start = paddingValues.calculateStartPadding(layoutDirection)
            ),
            isRefreshing = viewModel.isRefreshing && !showSortRefresh,
            onRefresh = {
                if (!viewModel.isRefreshing && !viewModel.isLoadMore) {
                    refreshingSort = false
                    viewModel.isPull = true
                    viewModel.refresh()
                }
            },

        ) {
            Box(Modifier.fillMaxSize()) {
                if (pendingInitialReplyJump && hasFeedSuccess) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = if (pendingInitialReplyJump && hasFeedSuccess) 0f else 1f },
                contentPadding = PaddingValues(top = if (overlayTop) effectiveTopPadding else 0.dp, bottom = paddingValues.calculateBottomPadding()),
                state = lazyListState
            ) {
                when (viewModel.feedState) {
                    LoadingState.Loading, LoadingState.Empty, is LoadingState.Error -> {
                        item(key = "feedState") {
                            Box(modifier = Modifier.fillParentMaxSize()) {
                                LoadingCard(
                                    modifier = Modifier.align(Alignment.Center),
                                    state = viewModel.feedState,
                                    onClick = if (viewModel.feedState is LoadingState.Loading) null
                                    else viewModel::refresh,
                                    isFeed = true,
                                )
                            }
                        }
                    }

                    is LoadingState.Success -> {
                        val response = (viewModel.feedState as LoadingState.Success).response
                        val replyUserAvatars = buildReplyAvatarMap(listOf(response))
                        if (!articleList.isNullOrEmpty()) {
                            ArticleItem(
                                response = response,
                                articleList = articleList,
                                onOpenLink = onOpenLink,
                                onCopyText = onCopyText,
                                onLike = {
                                    if (isLogin) {
                                        viewModel.onLike(
                                            response.id.orEmpty(),
                                            response.userAction?.like ?: 0,
                                            LikeType.FEED
                                        )
                                    }
                                },
                                onViewUser = onViewUser,
                            )
                        } else if (!miuix) {
                            item(key = "feed") {
                                androidx.compose.material3.Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 8.dp),
                                    shape = MaterialTheme.shapes.large,
                                    color = MaterialTheme.colorScheme.surfaceBright,
                                ) {
                                    androidx.compose.foundation.layout.Column(Modifier.fillMaxWidth()) {
                                        FeedHeader(
                                            modifier = Modifier.padding(horizontal = 16.dp),
                                            data = response,
                                            onViewUser = onViewUser,
                                            isFeedContent = true,
                                            isFeedTop = false,
                                        )
                                        FeedCard(
                                            isFeedContent = true,
                                            data = response,
                                            onViewUser = onViewUser,
                                            onViewFeed = onViewFeed,
                                            onOpenLink = onOpenLink,
                                            onCopyText = onCopyText,
                                            onReport = onReport,
                                            onLike = viewModel::onLike,
                                            onDelete = { id, deleteType, frid ->
                                                viewModel.frid = frid
                                                viewModel.onDelete(id, deleteType)
                                            },
                                            onBlockUser = {},
                                            isVoting = viewModel.isVoting,
                                            selectedVoteFilterOptionId = viewModel.voteOptionExtraKey.ifEmpty { null },
                                            onSubmitVote = viewModel::submitVote,
                                            onSelectVoteFilterOption = if (viewModel.isVoteFeed) {
                                                { optId ->
                                                    refreshingSort = miuix
                                                    viewModel.selectVoteOptionFilter(optId)
                                                }
                                            } else null,
                                        )
                                    }
                                }
                            }
                        } else {
                            item(key = "header") {
                                FeedHeader(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    data = response,
                                    onViewUser = onViewUser,
                                    isFeedContent = true,
                                    isFeedTop = false,
                                )
                            }
                            item(key = "feed") {
                                FeedCard(
                                    isFeedContent = true,
                                    data = response,
                                    onViewUser = onViewUser,
                                    onViewFeed = onViewFeed,
                                    onOpenLink = onOpenLink,
                                    onCopyText = onCopyText,
                                    onReport = onReport,
                                    onLike = viewModel::onLike,
                                    onDelete = { id, deleteType, frid ->
                                        viewModel.frid = frid
                                        viewModel.onDelete(id, deleteType)
                                    },
                                    onBlockUser = {},
                                    isVoting = viewModel.isVoting,
                                    selectedVoteFilterOptionId = viewModel.voteOptionExtraKey.ifEmpty { null },
                                    onSubmitVote = viewModel::submitVote,
                                    onSelectVoteFilterOption = if (viewModel.isVoteFeed) {
                                        { optId ->
                                            refreshingSort = miuix
                                            viewModel.selectVoteOptionFilter(optId)
                                        }
                                    } else null,
                                )
                            }
                        }

                        if (miuix) {
                            item(key = "sort") {
                                Box(
                                    modifier = Modifier.fillMaxWidth().then(
                                        if (pinSortInTopBar) Modifier.graphicsLayer { alpha = 0f } else Modifier
                                    )
                                ) {
                                    commentHeader(false)
                                }
                            }
                        } else {
                            stickyHeader(key = "sort") {
                                commentHeader(false)
                            }
                        }

                        if (viewModel.listType == "lastupdate_desc") {
                            if (!response.topReplyRows.isNullOrEmpty()) {
                                response.topReplyRows?.getOrNull(0)?.let { reply ->
                                    item(key = "topReplyRows") {
                                        FeedReplyCard(
                                            data = reply,
                                            onViewUser = onViewUser,
                                            onShowTotalReply = ::onShowTotalReply,
                                            onOpenLink = onOpenLink,
                                            onCopyText = onCopyText,
                                            onReport = onReport,
                                            onLike = viewModel::onLike,
                                            onDelete = { id, deleteType, frid ->
                                                viewModel.frid = frid
                                                viewModel.onDelete(id, deleteType)
                                            },
                                            onBlockUser = { uid, frid ->
                                                viewModel.frid = frid
                                                viewModel.onBlockUser(uid)
                                            },
                                            replyUserAvatars = replyUserAvatars,
                                            onReply = { rid, uid, username, frid, avatar ->
                                                viewModel.replyId = rid
                                                viewModel.replyUid = uid
                                                viewModel.replyName = username
                                                viewModel.replyAvatar = avatar
                                                viewModel.frid = frid
                                                viewModel.replyType = "reply"
                                                launchReply()
                                            },
                                        )
                                    }
                                }
                            }

                            if (!response.replyMeRows.isNullOrEmpty()) {
                                response.replyMeRows?.getOrNull(0)?.let { reply ->
                                    item(key = "replyMeRows") {
                                        FeedReplyCard(
                                            data = reply,
                                            onViewUser = onViewUser,
                                            onShowTotalReply = ::onShowTotalReply,
                                            onOpenLink = onOpenLink,
                                            onCopyText = onCopyText,
                                            onReport = onReport,
                                            onLike = viewModel::onLike,
                                            onDelete = { id, deleteType, frid ->
                                                viewModel.frid = frid
                                                viewModel.onDelete(id, deleteType)
                                            },
                                            onBlockUser = { uid, frid ->
                                                viewModel.frid = frid
                                                viewModel.onBlockUser(uid)
                                            },
                                            replyUserAvatars = replyUserAvatars,
                                            onReply = { rid, uid, username, frid, avatar ->
                                                viewModel.replyId = rid
                                                viewModel.replyUid = uid
                                                viewModel.replyName = username
                                                viewModel.replyAvatar = avatar
                                                viewModel.frid = frid
                                                viewModel.replyType = "reply"
                                                launchReply()
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (viewModel.feedState is LoadingState.Success) {

                    ItemCard(
                        loadingState = viewModel.loadingState,
                        loadMore = viewModel::loadMore,
                        isEnd = viewModel.isEnd,
                        onViewUser = onViewUser,
                        onViewFeed = onViewFeed,
                        onOpenLink = onOpenLink,
                        onCopyText = onCopyText,
                        onShowTotalReply = ::onShowTotalReply,
                        onReport = onReport,
                        onLike = viewModel::onLike,
                        onDelete = { id, deleteType, frid ->
                            viewModel.frid = frid
                            viewModel.onDelete(id, deleteType)
                        },
                        onBlockUser = { uid, frid ->
                            viewModel.frid = frid
                            viewModel.onBlockUser(uid)
                        },
                        onFollowUser = viewModel::onFollowUser,
                        onReply = { rid, uid, username, frid, avatar ->
                            viewModel.replyId = rid
                            viewModel.replyUid = uid
                            viewModel.replyName = username
                            viewModel.replyAvatar = avatar
                            viewModel.frid = frid
                            viewModel.replyType = "reply"
                            launchReply()
                        },
                    )

                    FooterCard(
                        footerState = viewModel.footerState,
                        loadMore = viewModel::loadMore,
                        isFeed = true
                    )

                }

            }
            }
            if ((shouldShowSortCard || (pendingInitialReplyJump && hasFeedSuccess)) && !miuix) {
                commentHeader(false)
            }

        }

    }

    var dragOffsetPx by remember { mutableFloatStateOf(0f) }
    var isDraggingSheet by remember { mutableStateOf(false) }
    val predictiveProgress = remember { androidx.compose.animation.core.Animatable(0f) }
    var sheetHeightPx by remember { mutableFloatStateOf(0f) }

    fun resetBottomSheet() {
        openBottomSheet = false
        dragOffsetPx = 0f
        isDraggingSheet = false
    }

    LaunchedEffect(openBottomSheet) {
        if (!openBottomSheet) {
            kotlinx.coroutines.delay(340)
            if (!openBottomSheet) {
                predictiveProgress.snapTo(0f)
                viewModel.resetReplyState()
            }
        } else {
            predictiveProgress.snapTo(0f)
        }
    }

    PredictiveBackHandler(enabled = openBottomSheet) { progressFlow ->
        try {
            progressFlow.collect { backEvent ->
                predictiveProgress.snapTo(backEvent.progress.coerceIn(0f, 1f))
            }
            resetBottomSheet()
        } catch (_: CancellationException) {
            predictiveProgress.animateTo(
                targetValue = 0f,
                animationSpec = androidx.compose.animation.core.tween(220, easing = FastOutSlowInEasing),
            )
        }
    }

    val topInsetPx = WindowInsets.systemBars.getTop(LocalDensity.current)
    val topInset = with(LocalDensity.current) { topInsetPx.toDp() }
    val sheetBg = if (miuix) top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme.surface
        else MaterialTheme.colorScheme.surfaceContainerLow
    val sheetShape = RoundedCornerShape(topStart = if (miuix) 26.dp else 28.dp, topEnd = if (miuix) 26.dp else 28.dp)
    val animatedDragOffset by animateFloatAsState(
        targetValue = dragOffsetPx,
        animationSpec = androidx.compose.animation.core.tween(220, easing = FastOutSlowInEasing),
        label = "replySheetDrag",
    )
    val effectiveDragOffset = if (isDraggingSheet) dragOffsetPx else animatedDragOffset
    val effectivePredictive = predictiveProgress.value

    AnimatedVisibility(
        visible = openBottomSheet,
        enter = androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(260)),
        exit = androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(280, easing = FastOutSlowInEasing)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f * (1f - effectivePredictive * 0.55f)))
                .clickable(
                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                    indication = null,
                    onClick = ::resetBottomSheet,
                ),
        )
    }

    AnimatedVisibility(
        visible = openBottomSheet,
        enter = slideInVertically(
            androidx.compose.animation.core.tween(320, easing = FastOutSlowInEasing)
        ) { it },
        exit = slideOutVertically(
            androidx.compose.animation.core.tween(300, easing = FastOutSlowInEasing)
        ) { it },
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(top = topInset + 24.dp),
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier
                .fillMaxSize()
                .onGloballyPositioned { sheetHeightPx = it.size.height.toFloat() }
                .graphicsLayer {
                    val predictiveOffset = effectivePredictive * (sheetHeightPx.coerceAtLeast(600f) * 0.35f)
                    translationY = (effectiveDragOffset + predictiveOffset).coerceAtLeast(0f)
                }
                .clip(sheetShape)
                .background(sheetBg)
                .clickable(
                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                ),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        detectVerticalDragGestures(
                            onDragStart = { isDraggingSheet = true },
                            onDragEnd = {
                                isDraggingSheet = false
                                if (dragOffsetPx > 180f) {
                                    resetBottomSheet()
                                } else {
                                    dragOffsetPx = 0f
                                }
                            },
                            onDragCancel = {
                                isDraggingSheet = false
                                dragOffsetPx = 0f
                            },
                            onVerticalDrag = { _, dragAmount ->
                                dragOffsetPx = (dragOffsetPx + dragAmount).coerceAtLeast(0f)
                            },
                        )
                    }
                    .padding(top = 10.dp, bottom = 8.dp, start = 16.dp, end = 8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .width(36.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(
                            (if (miuix) top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme.onSurfaceVariantSummary
                            else MaterialTheme.colorScheme.onSurfaceVariant).copy(alpha = 0.35f)
                        ),
                )
                Text(
                    text = "全部回复",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(top = 14.dp, bottom = 4.dp),
                )
                IconButton(
                    onClick = rememberHapticClick { resetBottomSheet() },
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(top = 8.dp),
                ) {
                    Icon(
                        imageVector = if (miuix) com.example.c001apk.compose.ui.component.design.MiuixSymbols.Close
                            else Icons.Default.Close,
                        contentDescription = "关闭",
                    )
                }
            }
            // 该界面没有横向手势语义，正文把拖拽交还给父级，斜向滑动同样能滚动
            if (!miuix && replyListState.canScrollBackward) {
                androidx.compose.material3.HorizontalDivider(
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                )
            }
            Box(modifier = Modifier.fillMaxSize()) {
                CompositionLocalProvider(LocalDragHandoffToParent provides true) {
                    LazyColumn(
                        state = replyListState,
                        contentPadding = PaddingValues(bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        ItemCard(
                            loadingState = viewModel.replyLoadingState,
                            loadMore = viewModel::loadMoreReply,
                            isEnd = viewModel.isEndReply,
                            onViewUser = { uid ->
                                onViewUser(uid)
                            },
                            onViewFeed = { id, isViewReply ->
                                resetBottomSheet()
                                onViewFeed(id, isViewReply)
                            },
                            onOpenLink = { url, title ->
                                onOpenLink(url, title)
                            },
                            onCopyText = {
                                context.copyText(it?.getAllLinkAndText?.richToString())
                            },
                            onReport = { id, type ->
                                resetBottomSheet()
                                onReport(id, type)
                            },
                            isTotalReply = true,
                            onLike = { id, like, likeType ->
                                viewModel.onLikeReply(id, like, likeType)
                            },
                            onDelete = { id, deleteType, _ ->
                                viewModel.onDeleteRely(id, deleteType)
                            },
                            onBlockUser = { uid, _ ->
                                viewModel.onBlockReplyUser(uid)
                            },
                            isReply2Reply = !viewModel.frid.isNullOrEmpty(),
                            onShowTotalReply = { id, uid, frid ->
                                viewModel.replyId = id
                                viewModel.replyUid = uid
                                viewModel.frid = frid
                                viewModel.resetReplyState()
                                viewModel.fetchTotalReply()
                            },
                            onReply = { rid, uid, username, _, avatar ->
                                viewModel.isSheet = true
                                viewModel.replyId = rid
                                viewModel.replyUid = uid
                                viewModel.replyName = username
                                viewModel.replyAvatar = avatar
                                viewModel.frid = null
                                viewModel.replyType = "reply"
                                launchReply()
                            },
                        )

                        FooterCard(
                            footerState = viewModel.replyFooterState,
                            loadMore = viewModel::loadMoreReply,
                            isFeed = true
                        )
                    }
                }
                if (miuix && replyListState.canScrollBackward) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                            .height(16.dp)
                            .background(
                                androidx.compose.ui.graphics.Brush.verticalGradient(
                                    listOf(sheetBg, Color.Transparent)
                                )
                            )
                    )
                }
            }
        }
    }
    }

    viewModel.toastText?.let {
        viewModel.resetToastText()
        context.makeToast(it)
    }

}

private inline fun <reified T : Parcelable> Intent.getParcelableExtraCompat(key: String): T? {
    return if (SDK_INT >= 33) {
        getParcelableExtra(key, T::class.java)
    } else {
        @Suppress("DEPRECATION")
        getParcelableExtra(key)
    }
}
