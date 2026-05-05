from docx import Document
from docx.shared import Pt, RGBColor, Inches, Cm
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.style import WD_STYLE_TYPE
from docx.oxml.ns import qn
from docx.oxml import OxmlElement
import copy

NAVY  = RGBColor(0x0D, 0x2E, 0x6E)
ORANGE= RGBColor(0xE8, 0x6C, 0x00)
BLACK = RGBColor(0x1A, 0x1A, 0x1A)
GRAY  = RGBColor(0x55, 0x55, 0x55)

doc = Document()

# ── Page margins ──────────────────────────────────────────────────────────────
for section in doc.sections:
    section.top_margin    = Cm(2.5)
    section.bottom_margin = Cm(2.5)
    section.left_margin   = Cm(2.5)
    section.right_margin  = Cm(2.5)

# ── Helper functions ──────────────────────────────────────────────────────────
def set_font(run, size, bold=False, color=BLACK, italic=False, name="Calibri"):
    run.font.name  = name
    run.font.size  = Pt(size)
    run.font.bold  = bold
    run.font.italic = italic
    run.font.color.rgb = color

def heading(text, level=1, color=NAVY, size=None):
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.LEFT
    r = p.add_run(text)
    sz = size or (20 if level==1 else 14 if level==2 else 12)
    set_font(r, sz, bold=True, color=color)
    # Bottom border for h2
    if level == 2:
        pPr = p._p.get_or_add_pPr()
        pBdr = OxmlElement('w:pBdr')
        bottom = OxmlElement('w:bottom')
        bottom.set(qn('w:val'), 'single')
        bottom.set(qn('w:sz'), '6')
        bottom.set(qn('w:space'), '4')
        bottom.set(qn('w:color'), 'E86C00')
        pBdr.append(bottom)
        pPr.append(pBdr)
    p.paragraph_format.space_before = Pt(10)
    p.paragraph_format.space_after  = Pt(4)
    return p

def body(text, bold=False, italic=False, color=BLACK, size=11, align=WD_ALIGN_PARAGRAPH.LEFT):
    p = doc.add_paragraph()
    p.alignment = align
    r = p.add_run(text)
    set_font(r, size, bold=bold, italic=italic, color=color)
    p.paragraph_format.space_after = Pt(4)
    return p

def bullet(text, level=0):
    p = doc.add_paragraph(style='List Bullet')
    p.paragraph_format.left_indent = Inches(0.25 * (level + 1))
    r = p.add_run(text)
    set_font(r, 11)
    p.paragraph_format.space_after = Pt(2)

def numbered(text):
    p = doc.add_paragraph(style='List Number')
    r = p.add_run(text)
    set_font(r, 11)
    p.paragraph_format.space_after = Pt(2)

def divider():
    p = doc.add_paragraph()
    pPr = p._p.get_or_add_pPr()
    pBdr = OxmlElement('w:pBdr')
    bottom = OxmlElement('w:bottom')
    bottom.set(qn('w:val'), 'single')
    bottom.set(qn('w:sz'), '4')
    bottom.set(qn('w:space'), '1')
    bottom.set(qn('w:color'), 'CCCCCC')
    pBdr.append(bottom)
    pPr.append(pBdr)
    p.paragraph_format.space_after = Pt(6)

def add_table(headers, rows):
    table = doc.add_table(rows=1+len(rows), cols=len(headers))
    table.style = 'Table Grid'
    # Header row
    hdr = table.rows[0]
    for i, h in enumerate(headers):
        cell = hdr.cells[i]
        cell.paragraphs[0].clear()
        r = cell.paragraphs[0].add_run(h)
        set_font(r, 10, bold=True, color=RGBColor(0xFF,0xFF,0xFF))
        cell.paragraphs[0].alignment = WD_ALIGN_PARAGRAPH.LEFT
        # Navy background
        tcPr = cell._tc.get_or_add_tcPr()
        shd = OxmlElement('w:shd')
        shd.set(qn('w:fill'), '0D2E6E')
        shd.set(qn('w:color'), 'auto')
        shd.set(qn('w:val'),  'clear')
        tcPr.append(shd)
    # Data rows
    for ri, row_data in enumerate(rows):
        row = table.rows[ri+1]
        fill = 'F4F7FF' if ri % 2 == 1 else 'FFFFFF'
        for ci, val in enumerate(row_data):
            cell = row.cells[ci]
            cell.paragraphs[0].clear()
            r = cell.paragraphs[0].add_run(val)
            set_font(r, 10)
            tcPr = cell._tc.get_or_add_tcPr()
            shd = OxmlElement('w:shd')
            shd.set(qn('w:fill'), fill)
            shd.set(qn('w:color'), 'auto')
            shd.set(qn('w:val'),  'clear')
            tcPr.append(shd)
    doc.add_paragraph()

def page_break():
    doc.add_page_break()

def mixed(parts, align=WD_ALIGN_PARAGRAPH.LEFT, size=11, after=4):
    """parts = list of (text, bold, italic, color)"""
    p = doc.add_paragraph()
    p.alignment = align
    p.paragraph_format.space_after = Pt(after)
    for text, bold, italic, color in parts:
        r = p.add_run(text)
        set_font(r, size, bold=bold, italic=italic, color=color or BLACK)
    return p

# ══════════════════════════════════════════════════════════════════════════════
# COVER PAGE
# ══════════════════════════════════════════════════════════════════════════════
doc.add_paragraph()
doc.add_paragraph()
doc.add_paragraph()

p_flag = doc.add_paragraph("🇮🇳")
p_flag.alignment = WD_ALIGN_PARAGRAPH.CENTER
p_flag.runs[0].font.size = Pt(36)

doc.add_paragraph()

p_title = doc.add_paragraph()
p_title.alignment = WD_ALIGN_PARAGRAPH.CENTER
r1 = p_title.add_run("BharatSync")
set_font(r1, 32, bold=True, color=ORANGE)

p_sub = doc.add_paragraph()
p_sub.alignment = WD_ALIGN_PARAGRAPH.CENTER
r2 = p_sub.add_run("Project Report")
set_font(r2, 18, bold=True, color=NAVY)

doc.add_paragraph()
divider()
doc.add_paragraph()

for label, val in [("Course Code", "CSE225"), ("Course Title", "Developing Android Apps")]:
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    rb = p.add_run(f"{label}: ")
    set_font(rb, 12, bold=True, color=NAVY)
    rv = p.add_run(val)
    set_font(rv, 12, color=BLACK)

doc.add_paragraph()
divider()
doc.add_paragraph()

p_sub2 = doc.add_paragraph()
p_sub2.alignment = WD_ALIGN_PARAGRAPH.CENTER
rs = p_sub2.add_run("Submitted By:")
set_font(rs, 12, bold=True, color=NAVY)

for label, val in [("Name", "K. Shyam Charan Reddy"), ("Registration No.", "12322637")]:
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    rb = p.add_run(f"{label}: ")
    set_font(rb, 12, bold=True)
    rv = p.add_run(val)
    set_font(rv, 12)

doc.add_paragraph()

p_sub3 = doc.add_paragraph()
p_sub3.alignment = WD_ALIGN_PARAGRAPH.CENTER
rs2 = p_sub3.add_run("Submitted To:")
set_font(rs2, 12, bold=True, color=NAVY)

for line in ["Dr. Anuj Sharma",
             "School of Computer Science & Engineering",
             "LOVELY PROFESSIONAL UNIVERSITY",
             "Punjab, India — Spring 2025"]:
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    r = p.add_run(line)
    bold = "LOVELY" in line or "Dr." in line
    set_font(r, 12, bold=bold)

page_break()

# ══════════════════════════════════════════════════════════════════════════════
# DECLARATION
# ══════════════════════════════════════════════════════════════════════════════
heading("DECLARATION", level=2)
body(
    "I, K. Shyam Charan Reddy, a student of Bachelor of Technology under CSE discipline at Lovely "
    "Professional University, Punjab, hereby declare that all the information furnished in this "
    "project report is based on my own work and is genuine. The project BharatSync has been "
    "developed by me as part of the coursework for CSE225 — Developing Android Apps.",
    size=11
)
doc.add_paragraph()
mixed([("Your Name: ", True, False, NAVY), ("K. Shyam Charan Reddy", False, False, None)])
mixed([("Registration Number: ", True, False, NAVY), ("12322637", False, False, None)])
divider()

# TABLE OF CONTENTS
heading("Table of Contents", level=2)
for item in [
    "1. Project Description",
    "2. Technology Used (Front End / Back End)",
    "3. Screenshots of the Project",
    "4. Conclusion",
    "5. Future Scope",
    "6. GitHub URL Link",
]:
    body(item, size=11)

page_break()

# ══════════════════════════════════════════════════════════════════════════════
# SECTION 1
# ══════════════════════════════════════════════════════════════════════════════
heading("1. Project Description", level=2)

heading("1.1 Introduction", level=3)
body(
    "BharatSync is an AI-powered Android application built to promote the Atmanirbhar Bharat "
    "(Self-Reliant India) and Vocal for Local initiatives. It bridges the gap between modern "
    "travelers and India's rich, often-overlooked cultural heritage by leveraging Artificial "
    "Intelligence, real-time mapping, and gamification.",
    size=11
)
body(
    "The application was developed for the AICTE Student Innovation Challenge and targets domestic "
    "tourists, cultural enthusiasts, and travelers who wish to discover authentic India beyond the "
    "mainstream tourist circuit.",
    size=11
)

heading("1.2 Purpose & Motivation", level=3)
body("India has thousands of heritage sites, GI-tagged products, and local artisans that remain "
     "undiscovered by most travelers. BharatSync was created with a clear mission:", size=11)
for b in [
    "Discover – Hidden heritage gems not listed on mainstream travel apps.",
    "Support – GI-tagged local artisans and Swadeshi products.",
    "Engage – Users through gamification (Digital Heritage Passport with badges and points).",
    "Plan – Personalized AI-generated travel itineraries focused on authentic local experiences.",
]:
    bullet(b)

heading("1.3 Scope of the Project", level=3)
add_table(
    ["Domain", "Description"],
    [
        ["User Authentication",   "Secure login/registration via Firebase Authentication"],
        ["Hidden Gems Map",       "Real-time map of 15+ curated heritage sites + OpenStreetMap live data"],
        ["AI Itinerary Planner",  "Groq-powered (Llama 3.3-70B) personalized travel planning"],
        ["GI Tag Scanner",        "ML Kit-based QR/barcode scanner for local handicrafts"],
        ["Heritage Passport",     "Gamified progress system — points, badges, visit tracking"],
        ["Cultural Calendar",     "Pan-India festival directory with one-tap itinerary generation"],
        ["Explore Screen",        "Curated discovery feed of local spots and cultural events"],
    ]
)

heading("1.4 Target Users", level=3)
for b in [
    "Primary: Domestic tourists aged 18–45 interested in authentic, non-mainstream Indian culture.",
    "Secondary: International travelers seeking unique cultural immersion experiences.",
    "Tertiary: Local artisans and heritage tourism operators who benefit from increased visibility.",
]:
    bullet(b)

page_break()

# ══════════════════════════════════════════════════════════════════════════════
# SECTION 2
# ══════════════════════════════════════════════════════════════════════════════
heading("2. Technology Used", level=2)

heading("2.1 Front End (Android UI)", level=3)
body("The entire UI is built using Jetpack Compose — Google's modern, declarative UI toolkit for "
     "Android. All screens are written in Kotlin and follow Material Design 3 principles.", size=11)

add_table(
    ["Technology", "Version / Details", "Purpose"],
    [
        ["Jetpack Compose", "BOM 2024.x",    "Declarative Android UI framework"],
        ["Material Design 3", "Compose Material3", "Component library & theming system"],
        ["Kotlin",          "1.9+",           "Primary programming language"],
        ["Jetpack Navigation", "2.7.7",       "Type-safe screen navigation with deep links"],
        ["CameraX",         "1.3.x",          "Camera integration for the Scanner screen"],
        ["OSMDroid",        "Latest",          "Free OpenStreetMap tile rendering (no billing)"],
    ]
)

heading("UI Screens", level=3)
for item in [
    "Login / Register Screen — Firebase email/password authentication with animated transitions",
    "Home Screen — Dashboard with 'Gem of the Day,' quick navigation tiles, and heritage stats",
    "Map Screen — Interactive OSMDroid map with 15 seeded heritage site markers + live OSM fetch",
    "Itinerary Screen — AI chat-style interface for generating multi-day travel plans",
    "Scanner Screen — CameraX viewfinder + ML Kit barcode detection overlay",
    "Explore Screen — Scrollable discovery feed of cultural sites",
    "Cultural Calendar Screen — Filterable list of India's major festivals",
    "Heritage Passport Screen — User's gamified progress: badges, points, visit counts",
]:
    numbered(item)

heading("2.2 Back End & Services", level=3)
add_table(
    ["Technology", "Role"],
    [
        ["Firebase Authentication",    "User sign-in, registration, and session management"],
        ["Room Database (SQLite)",      "Local offline persistence for heritage sites and user passport"],
        ["Retrofit 2",                 "HTTP client for REST API communication"],
        ["Groq API (Llama 3.3-70B)",   "LLM inference for AI itinerary generation"],
        ["Overpass API (OpenStreetMap)","Free, no-key heritage site data across India"],
        ["BharatSync Internal API",    "Backend at api.bharatsync.com for additional features"],
    ]
)

heading("2.3 AI & Machine Learning", level=3)
add_table(
    ["Component", "Technology", "Details"],
    [
        ["AI Itinerary Planner", "Groq (Llama 3.3-70B-versatile)",
         "Generates day-by-day itineraries themed around Atmanirbhar Bharat with local food, hidden gems, GI artisans, and festivals"],
        ["GI Tag Scanner", "ML Kit Barcode Scanning",
         "Scans QR codes on GI-tagged products in real-time; maps to handicraft database via GiTagAnalyzer"],
        ["Object Detection", "ML Kit Object Detection",
         "Supplementary visual recognition for handicraft items"],
    ]
)

heading("2.4 Architecture & Design Patterns", level=3)
body("BharatSync follows Clean Architecture principles with MVVM (Model-View-ViewModel):", size=11)
for line in [
    "UI Layer (Compose Screens)",
    "    ↓",
    "ViewModel Layer (StateFlow + Hilt)",
    "    ↓",
    "Repository Layer (Single Source of Truth)",
    "    ↓",
    "Data Sources (Room DB + Retrofit APIs + Firebase)",
]:
    p = doc.add_paragraph()
    r = p.add_run(line)
    set_font(r, 10, color=GRAY)
    p.paragraph_format.left_indent = Inches(0.5)
    p.paragraph_format.space_after = Pt(1)

doc.add_paragraph()
add_table(
    ["Pattern", "Tool"],
    [
        ["Dependency Injection", "Hilt (Dagger) — @Module, @Singleton, @Provides"],
        ["Reactive State",       "Kotlin StateFlow & Flow"],
        ["Offline-First",        "Room with 7-day cache TTL for heritage data"],
        ["Async Handling",       "Kotlin Coroutines (Dispatchers.IO)"],
    ]
)

heading("2.5 Build Configuration", level=3)
add_table(
    ["Tool", "Purpose"],
    [
        ["Gradle KTS (Kotlin DSL)", "Build configuration with version catalog (libs.versions.toml)"],
        ["KSP",                    "Compile-time code generation for Hilt and Room"],
        ["Google Services Plugin", "Firebase integration and configuration"],
        ["BuildConfig",            "Securely injects GROQ_API_KEY from local.properties at build time"],
    ]
)
for b in ["Min SDK: 26 (Android 8.0) — covers ~95% of active Android devices",
          "Target SDK: 36 (Android 14)", "Language: Kotlin (JVM Target 17)"]:
    bullet(b)

page_break()

# ══════════════════════════════════════════════════════════════════════════════
# SECTION 3
# ══════════════════════════════════════════════════════════════════════════════
heading("3. Screenshots of the Project", level=2)

screens = [
    ("3.1 Login & Registration Screen",
     "The login screen features a full-gradient background with saffron and deep blue tones, "
     "animated slide-in transitions, and toggles between Login and Register modes. Firebase "
     "Authentication handles secure credential management.",
     ["Email & password fields with show/hide password toggle",
      "Register mode with display name input",
      "Animated error messaging",
      "Bottom navigation bar appears post-authentication"]),
    ("3.2 Home Screen — Dashboard",
     "'Gem of the Day' — A randomly selected heritage site card with historical significance and "
     "a 'Plan a Visit' button. Quick-action tiles for Map, Planner, Scanner, Calendar, Explore. "
     "Heritage Stats showing visited sites count, scan count, and earned badges.",
     []),
    ("3.3 Map Screen — Hidden Gems",
     "An interactive OSMDroid map rendering India's heritage gems.",
     ["15 curated seed sites pre-loaded (Taj Mahal, Hampi, Ajanta Caves, Qutub Minar, Konark, etc.)",
      "Live OpenStreetMap data fetched via Overpass API with a focused Overpass QL query",
      "7-day local cache using Room Database to support offline access",
      "Each marker tap shows site name, festival info, and an 'Add to Itinerary' button"]),
    ("3.4 AI Itinerary Planner",
     "Powered by Groq's Llama 3.3-70B model.",
     ["User inputs destination, number of days, and interests",
      "AI generates a detailed multi-day itinerary with Morning/Afternoon/Evening breakdown",
      "Includes local food recommendations, hidden gem spots, GI artisan visits, festival alerts",
      "Pre-filled navigation from Map and Cultural Calendar screens via deep links"]),
    ("3.5 GI Tag Scanner",
     "Real-time GI tag scanning using CameraX and ML Kit.",
     ["CameraX provides real-time camera preview",
      "ML Kit Barcode Scanner (FORMAT_QR_CODE) processes each frame",
      "Decoded QR code value is mapped to the Handicraft database",
      "Displays product name, GI tag, artisan ID, price, and Swadeshi verification badge"]),
    ("3.6 Cultural Calendar",
     "A scrollable directory of India's major festivals including Diwali, Holi, Durga Puja, "
     "Navratri, Onam, Pongal, Eid, Christmas and 15+ more. Each entry shows festival emoji, "
     "month, region, and a short description. 'Plan a Trip' button pre-fills the AI Itinerary "
     "Planner with the festival's associated location.",
     []),
    ("3.7 Heritage Passport",
     "A gamified user profile screen.",
     ["Accumulated Points — earned by visiting sites and scanning GI tags",
      "Unlocked Badges — e.g., Taj_Mahal_Explorer, Kanjeevaram_Scan, Hampi_Pioneer",
      "Visit Count & Scan Count — persisted in Room Database offline-first",
      "Synced via Firebase Firestore when online"]),
]

for title, desc, bullets_list in screens:
    heading(title, level=3)
    body(desc, size=11)
    for b in bullets_list:
        bullet(b)
    doc.add_paragraph()

page_break()

# ══════════════════════════════════════════════════════════════════════════════
# SECTION 4 — CONCLUSION
# ══════════════════════════════════════════════════════════════════════════════
heading("4. Conclusion", level=2)
body(
    "BharatSync successfully demonstrates how modern Android development technologies can be "
    "combined with AI and open-data APIs to build a culturally meaningful, production-grade "
    "application. The project achieved all its core objectives:",
    size=11
)
for b in [
    "Cultural Discovery — Users explore 15+ curated hidden gems on a live map, with real-time "
    "OpenStreetMap enrichment, without requiring any paid mapping API.",
    "AI-Powered Planning — Groq LLM integration (Llama 3.3-70B) delivers high-quality, "
    "Atmanirbhar Bharat-themed travel itineraries at zero cost.",
    "GI Tag Ecosystem — ML Kit barcode scanner bridges the physical and digital worlds for "
    "Swadeshi products, directly supporting local artisan discoverability.",
    "Gamification & Engagement — The Heritage Passport system (points, badges, visit tracking) "
    "creates a compelling loop encouraging users to explore more of India's cultural heritage.",
    "Offline-First Architecture — Room Database with 7-day cache TTL ensures the app is fully "
    "functional without internet — critical for heritage sites in remote India.",
]:
    bullet(b)

body(
    "The development process reinforced best practices in Clean Architecture, MVVM, Dependency "
    "Injection with Hilt, and reactive programming with Kotlin Coroutines and StateFlow. The "
    "result is a modular, testable, and scalable Android application aligned with India's Digital "
    "India and Atmanirbhar Bharat missions.",
    size=11
)

divider()

# ══════════════════════════════════════════════════════════════════════════════
# SECTION 5 — FUTURE SCOPE
# ══════════════════════════════════════════════════════════════════════════════
heading("5. Future Scope", level=2)
add_table(
    ["#", "Feature", "Description"],
    [
        ["1",  "Community Reviews",          "Users post reviews and photos for heritage sites"],
        ["2",  "AR Heritage Tours",          "Augmented Reality overlays at heritage sites using ARCore"],
        ["3",  "Artisan Direct Marketplace", "In-app e-commerce for GI-tagged products"],
        ["4",  "Multilingual Support",       "Itineraries in Hindi, Tamil, Telugu, Bengali"],
        ["5",  "Offline Map Tiles",          "Pre-download OSMDroid tiles for key heritage regions"],
        ["6",  "Social Sharing",             "Share Heritage Passport badges to social platforms"],
        ["7",  "Government Integration",     "Sync with ASI (Archaeological Survey of India) data feeds"],
        ["8",  "Festival Notifications",     "Push notifications for upcoming local festivals"],
        ["9",  "AI Photo Analysis",          "ML Kit image labeling to identify heritage sites from photos"],
        ["10", "Wearable Support",           "Wear OS companion app to show nearby heritage gems"],
    ]
)

divider()

# ══════════════════════════════════════════════════════════════════════════════
# SECTION 6 — GITHUB
# ══════════════════════════════════════════════════════════════════════════════
heading("6. GitHub URL Link", level=2)
mixed([("Repository: ", True, False, NAVY),
       ("https://github.com/shyam-charan/BharatSync", False, False, BLACK)])
body("(Link to be updated upon public repository creation)", italic=True, color=GRAY, size=10)

divider()

# REFERENCES
heading("References", level=2)
refs = [
    "Android Developers Documentation — Jetpack Compose, CameraX, Room, Navigation — https://developer.android.com",
    "Google ML Kit — Barcode Scanning API — https://developers.google.com/ml-kit/vision/barcode-scanning",
    "Groq Documentation — Llama 3.3-70B API — https://console.groq.com/docs",
    "OpenStreetMap Overpass API — https://overpass-api.de",
    "OSMDroid — Android Maps Library — https://github.com/osmdroid/osmdroid",
    "Firebase Authentication — https://firebase.google.com/docs/auth",
    "Dagger Hilt — Dependency Injection for Android — https://dagger.dev/hilt",
    "AICTE — Student Innovation Challenge — https://www.aicte-india.org",
]
for i, ref in enumerate(refs, 1):
    p = doc.add_paragraph()
    rn = p.add_run(f"{i}. ")
    set_font(rn, 10, bold=True)
    rv = p.add_run(ref)
    set_font(rv, 10)
    p.paragraph_format.space_after = Pt(2)

doc.add_paragraph()
p_end = doc.add_paragraph()
p_end.alignment = WD_ALIGN_PARAGRAPH.CENTER
r_end = p_end.add_run("End of Report\n\nK. Shyam Charan Reddy | 12322637 | CSE225 | Lovely Professional University | Spring 2025")
set_font(r_end, 10, italic=True, color=GRAY)

# ── Save ──────────────────────────────────────────────────────────────────────
out = "/home/shyam-charan/Documents/BharatSync_Project_Report.docx"
doc.save(out)
print(f"Saved → {out}")
