package com.example.data.repository

import com.example.data.local.NoticeDao
import com.example.data.model.Notice
import kotlinx.coroutines.flow.Flow

class NoticeRepository(private val noticeDao: NoticeDao) {

    val allNotices: Flow<List<Notice>> = noticeDao.getAllNoticesFlow()
    val bookmarkedNotices: Flow<List<Notice>> = noticeDao.getBookmarkedNoticesFlow()

    suspend fun updateBookmarkState(id: Int, isBookmarked: Boolean) {
        noticeDao.updateBookmarkStatus(id, isBookmarked)
    }

    suspend fun populateInitialDataIfNeeded() {
        if (noticeDao.getNoticeCount() == 0) {
            val initialNotices = listOf(
                Notice(
                    title = "Undergraduate Admission Circular 2026-2027",
                    category = "Admission",
                    publishDate = "May 18, 2026",
                    shortDescription = "Online application process, requirements, and key deadlines for undergraduate programs at Sher-e-Bangla Agricultural University (SAU).",
                    fullBody = "The Admission Committee of Sher-e-Bangla Agricultural University (SAU) invites online applications for admission to the first-year undergraduate programs. Faculties offering enrollment include Agriculture, Agribusiness Management, Animal Science & Veterinary Medicine, and Fisheries, Aquaculture & Marine Science.\n\nKey Dates:\n- Application starts: May 25, 2026\n- Application ends: June 20, 2026\n- Admission Test: July 10, 2026\n\nEligibility:\n- Candidates must have completed SSC in 2023/2024 and HSC in 2025/2026 with science backgrounds.\n- Combined minimum GPA of 8.0 without any fourth subject.\n\nFor online registration and instruction manual, visit http://sau.edu.bd/admission.",
                    attachmentUrl = "https://sau.edu.bd/admission"
                ),
                Notice(
                    title = "MS & PhD Enrollment for Summer Semester 2026",
                    category = "Academic",
                    publishDate = "May 15, 2026",
                    shortDescription = "Admissions open for postgraduate (MS and PhD) programs under the Post Graduate Studies (PGS) office.",
                    fullBody = "Applications are invited from qualified candidates for admission into MS & PhD programs for the Summer Semester 2026. Interested candidates can apply online or collect forms from the Postgraduate Studies office.\n\nImportant Instructions:\n- Submit the hardcopy of completed applications to the Dean, Postgraduate Studies on or before June 5, 2026.\n- Entrance examinations will be conducted in the corresponding departmental seminar rooms.\n- Please bring original academic transcripts and three recommendation letters during the written test.",
                    attachmentUrl = "https://sau.edu.bd"
                ),
                Notice(
                    title = "3rd Convocation Registration Date Extension Notice",
                    category = "Events",
                    publishDate = "May 10, 2026",
                    shortDescription = "Registration timeline extended for the graduating batches of 2020 through 2025 for the upcoming 3rd Convocation of SAU.",
                    fullBody = "On popular demand from alumni, the Vice-Chancellor has approved the extension of registration for the 3rd Convocation of Sher-e-Bangla Agricultural University.\n\nRegistered graduates will receive their academic gowns, hoods, convocation gifts, and dinner vouchers on the days designated by the registry department.\n\nNew Registration Deadline: June 15, 2026.\nOnline portal link: http://sauportal.edu.bd/convocation",
                    attachmentUrl = "https://sau.edu.bd"
                ),
                Notice(
                    title = "Office Timing Adjustment during Summer Holiday Session",
                    category = "Administrative",
                    publishDate = "May 08, 2026",
                    shortDescription = "Revised office hours and schedule for general administration, library, and accounts departments.",
                    fullBody = "This is to inform all faculty members, officers, and staff of Sher-e-Bangla Agricultural University that the university office timing will be rescheduled starting May 12, 2026.\n\nSummer Hours:\n- Sunday to Thursday: 8:30 AM to 3:30 PM (lunch break: 1:00 PM to 1:30 PM).\n- Emergency services (Electricity, Water, Medical, Main Security Gate) will remain functional 24/7 without modifications.",
                    attachmentUrl = "https://sau.edu.bd"
                ),
                Notice(
                    title = "Call for Research Proposals: SARES Grant 2026-2027",
                    category = "Academic",
                    publishDate = "May 02, 2026",
                    shortDescription = "The Sher-e-Bangla Agricultural University Research System (SARES) invites innovative research projects on sustainable and smart agriculture.",
                    fullBody = "SARES invites faculty members and principal researchers to submit project proposals for the fiscal year 2026-2027. Priority areas include:\n- Precision Farming & IoT in Crop Production\n- Climate-resilient varieties for the saline coastal belts\n- Vaccine development for domestic livestock\n- Innovative aquaculture feeds and pond management\n\nGrant value up to BDT 5,00,000 per project. Submit proposals through the standard SAU research portal or directly to Director, SARES.",
                    attachmentUrl = "https://sau.edu.bd/page?name=research-system"
                ),
                Notice(
                    title = "Upcoming Inter-Faculty Athletics Championship Schedule",
                    category = "Events",
                    publishDate = "April 28, 2026",
                    shortDescription = "Detailed schedule and game registration guidelines for the Inter-Faculty Athletics Championship at SAU Central Playground.",
                    fullBody = "The Physical Education Section of SAU is pleased to announce the schedule for the annual inter-faculty athletics meet. All undergraduate students can register through their respective student representatives.\n\nKey details:\n- Events: 100m, 200m, 800m sprints, long jump, high jump, shot put, and chess.\n- Match dates: June 1 to June 4, 2026\n- Opening Ceremony: Presided over by the honorable Vice-Chancellor.",
                    attachmentUrl = "https://sau.edu.bd"
                ),
                Notice(
                    title = "Central Library Access & E-Resource Registration Tutorial",
                    category = "Academic",
                    publishDate = "April 25, 2026",
                    shortDescription = "E-resource access instructions for remote login to international journals, agri-databases, and e-books.",
                    fullBody = "To assist researchers and students, the Central Library of SAU has set up an institutional remote access system. Users can read thousands of international journals related to agribusiness, biotechnology, entomology, and veterinary sciences.\n\nRegistration steps:\n1. Open http://sau.edu.bd/page?name=library\n2. Submit your institutional email address (@sau.edu.bd)\n3. Verify your OTP and set a personal library access password.",
                    attachmentUrl = "https://sau.edu.bd/page?name=library"
                )
            )
            noticeDao.insertNotices(initialNotices)
        }
    }

    suspend fun syncLiveNotices() {
        try {
            val liveNotices = com.example.data.remote.SauNetworkService.fetchLiveNotices()
            if (liveNotices.isNotEmpty()) {
                val existingList = noticeDao.getAllNotices()
                val existingMap = existingList.associateBy { it.title }
                
                val noticesToInsert = liveNotices.map { liveNotice ->
                    val existing = existingMap[liveNotice.title]
                    if (existing != null) {
                        // Preserve the local bookmark state and exact database ID
                        liveNotice.copy(id = existing.id, isBookmarked = existing.isBookmarked)
                    } else {
                        liveNotice
                    }
                }
                noticeDao.insertNotices(noticesToInsert)
            }
        } catch (e: Exception) {
            android.util.Log.e("NoticeRepository", "Failed to sync live notices: ${e.message}")
        }
    }
}
