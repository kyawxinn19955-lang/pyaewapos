package com.example.pos.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.FirstPage
import androidx.compose.material.icons.filled.LastPage
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pos.util.AppLanguage

@Composable
fun PaginationControls(
    currentPage: Int,
    totalPages: Int,
    pageSize: Int,
    totalItems: Int,
    onPageChange: (Int) -> Unit,
    onPageSizeChange: (Int) -> Unit,
    appLanguage: AppLanguage,
    modifier: Modifier = Modifier,
    pageSizeOptions: List<Int> = listOf(5, 10, 20, 50)
) {
    var pageSizeMenuExpanded by remember { mutableStateOf(false) }

    val startItem = if (totalItems == 0) 0 else ((currentPage - 1) * pageSize) + 1
    val endItem = (currentPage * pageSize).coerceAtMost(totalItems)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 6.dp),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Items Per Page Dropdown & Item Range Count
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    OutlinedButton(
                        onClick = { pageSizeMenuExpanded = true },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .height(34.dp)
                            .testTag("pagination_page_size_button")
                    ) {
                        Text(
                            text = "$pageSize / page",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    DropdownMenu(
                        expanded = pageSizeMenuExpanded,
                        onDismissRequest = { pageSizeMenuExpanded = false }
                    ) {
                        pageSizeOptions.forEach { size ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "$size items per page",
                                        fontWeight = if (size == pageSize) FontWeight.Bold else FontWeight.Normal,
                                        color = if (size == pageSize) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                    )
                                },
                                onClick = {
                                    onPageSizeChange(size)
                                    pageSizeMenuExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Text(
                    text = "$startItem-$endItem of $totalItems",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )
            }

            // Right: Navigation Buttons (First, Prev, Page indicator, Next, Last)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // First Page Button
                FilledTonalIconButton(
                    onClick = { onPageChange(1) },
                    enabled = currentPage > 1,
                    modifier = Modifier
                        .size(32.dp)
                        .testTag("pagination_first_page_button"),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.FirstPage,
                        contentDescription = "First Page",
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Prev Page Button
                FilledTonalIconButton(
                    onClick = { onPageChange((currentPage - 1).coerceAtLeast(1)) },
                    enabled = currentPage > 1,
                    modifier = Modifier
                        .size(32.dp)
                        .testTag("pagination_prev_page_button"),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "Previous Page",
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Page Number Bubble
                Box(
                    modifier = Modifier
                        .height(30.dp)
                        .background(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$currentPage / $totalPages",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }

                // Next Page Button
                FilledTonalIconButton(
                    onClick = { onPageChange((currentPage + 1).coerceAtMost(totalPages)) },
                    enabled = currentPage < totalPages,
                    modifier = Modifier
                        .size(32.dp)
                        .testTag("pagination_next_page_button"),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Next Page",
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Last Page Button
                FilledTonalIconButton(
                    onClick = { onPageChange(totalPages) },
                    enabled = currentPage < totalPages,
                    modifier = Modifier
                        .size(32.dp)
                        .testTag("pagination_last_page_button"),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.LastPage,
                        contentDescription = "Last Page",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
