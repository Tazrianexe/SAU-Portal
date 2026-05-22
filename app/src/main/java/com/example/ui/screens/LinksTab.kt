package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class PortalLink(
    val title: String,
    val description: String,
    val url: String,
    val icon: ImageVector,
    val tag: String
)

@Composable
fun LinksTab(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    val links = listOf(
        PortalLink(
            title = "Official University Website",
            description = "Main gateway to university publications, historical news, administration statements, and general information.",
            url = "https://sau.edu.bd",
            icon = Icons.Default.Language,
            tag = "official_website"
        ),
        PortalLink(
            title = "SAU Student Automation Portal",
            description = "Undergraduate and postgraduate students' self-service zone for registration, fees payment, and profile updates.",
            url = "http://sauportal.edu.bd",
            icon = Icons.Default.AccountCircle,
            tag = "student_portal"
        ),
        PortalLink(
            title = "Academic Results Portal",
            description = "Easily check semester final GPA, transcripts, examination results, and history archives.",
            url = "http://sauportal.edu.bd",
            icon = Icons.Default.Feed,
            tag = "results_portal"
        ),
        PortalLink(
            title = "Undergrad & Grad Admission",
            description = "Admission application portal, eligible student lists, instructions, and circular parameters.",
            url = "https://sau.edu.bd/admission",
            icon = Icons.Default.HowToReg,
            tag = "admission_portal"
        ),
        PortalLink(
            title = "SAU Central Library",
            description = "Access remote online journals, international agri-databases, digital cataloging, and thesis papers.",
            url = "https://sau.edu.bd",
            icon = Icons.Default.MenuBook,
            tag = "library_portal"
        ),
        PortalLink(
            title = "SAU Research System (SARES)",
            description = "Explore research publications, current research grants, scientific papers, and agri-science projects.",
            url = "https://sau.edu.bd",
            icon = Icons.Default.Science,
            tag = "sares_portal"
        ),
        PortalLink(
            title = "Faculty & Officers Directory",
            description = "Full list of departments, professors, researchers, and operational officers with emails and desks.",
            url = "https://sau.edu.bd",
            icon = Icons.Default.Groups,
            tag = "faculty_directory"
        )
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Explanatory Banner (Atmospheric M3 design)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.2f)
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Language,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = "The links below redirect you securely to the official sau.edu.bd internet portals using your phone's default browser.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 20.sp
                )
            }
        }

        // Title
        Text(
            text = "Official Web Portals",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        // Render Links
        links.forEach { link ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(link.url))
                        context.startActivity(intent)
                    }
                    .testTag("link_card_${link.tag}"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Row(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = link.icon,
                            contentDescription = link.title,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = link.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = link.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 16.sp,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.OpenInNew,
                        contentDescription = "Open in browser",
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
