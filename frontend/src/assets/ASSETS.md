# MediCore AI — Image Asset Registry
# =====================================
# All images provided by the project owner.
# Saved and catalogued here for Phase 4 (React frontend) implementation.
# DO NOT delete or rename files without updating all import references.

## ASSET INVENTORY
# ─────────────────────────────────────────────────────────────────────────────

## 1. HERO BANNER IMAGE
# File:    src/assets/images/hero/hero-banner.png
# Source:  Provided by project owner (composite healthcare image)
# Content: Female doctor in white coat, hospital background with holographic
#          medical UI overlays, MediCore AI branding, tagline text, and three
#          staff portrait photos (older male doctor, female nurse, male doctor)
# Usage:
#   - Landing page hero section background/main visual
#   - Page title overlay: "Intelligent Healthcare. Faster Decisions. Better Care."
#   - Three staff portraits extracted for doctor directory cards
# Dimensions: ~1200x628px (banner aspect ratio)
# Color theme: White, blue, teal — matches MediCore AI brand perfectly

## 2. LOGO WITH TEXT
# File:    src/assets/images/brand/medicore-logo.svg
# Source:  Provided by project owner
# Content: Medical cross icon (teal/blue gradient rounded square) + 
#          "MediCore AI" wordmark (dark navy "MediCore" + blue "AI")
#          Tagline: "SMARTER CARE. HEALTHIER TOMORROW."
# Usage:
#   - Left sidebar header (authenticated pages)
#   - Landing page navigation bar
#   - Login/register page header
#   - Email templates / documentation
# Style: Clean, modern healthcare SaaS branding

## 3. APP ICON / FAVICON
# File:    src/assets/images/brand/medicore-icon.svg
#          public/favicon.svg  (copy for browser tab)
# Source:  Provided by project owner
# Content: Rounded square with blue-to-teal gradient, white medical cross
#          with circular center element (modern medical + tech motif)
# Usage:
#   - Browser favicon (public/favicon.ico / favicon.png)
#   - PWA app icon (manifest.json)
#   - Sidebar collapsed state (icon-only view)
#   - Mobile home screen icon
#   - Loading spinner background

## EXTRACTED STAFF PORTRAITS (from hero banner, cropped for use)
# These will be cropped/extracted from hero-banner.png during Phase 4:
#   staff-doctor-male.png   — Older male doctor with glasses, white coat
#   staff-nurse-female.png  — Young female nurse, blue scrubs with clipboard  
#   staff-doctor-young.png  — Young male doctor, blue scrubs

## COLOR PALETTE (extracted from provided images)
# Primary Navy:    #0a1628  (dark text, sidebar background)
# Brand Teal:      #00b5d8  (MediCore AI "AI" text, icon gradient)
# Brand Blue:      #1a56db  (icon gradient, link colors)
# Gradient Start:  #0ea5e9  (icon top-left)
# Gradient End:    #06b6d4  (icon bottom-right)
# White:           #ffffff  (text on dark, card backgrounds)
# Light Blue BG:   #e8f4fd  (hero background wash)

## PHASE 4 USAGE MAP
# ─────────────────────────────────────────────────────────────────────────────
# Component                    Asset Used
# ──────────────────────────── ──────────────────────────────────────────────
# <LandingPage> hero           hero-banner.png
# <Navbar> logo                medicore-logo.svg
# <Sidebar> logo               medicore-logo.svg
# <Sidebar> collapsed icon     medicore-icon.svg
# <LoginPage> header           medicore-logo.svg
# <DoctorCard> avatar          staff-doctor-*.png (extracted)
# Browser tab favicon          medicore-icon.svg → public/favicon.svg
# PWA manifest icon            medicore-icon.svg
# Loading screen               medicore-icon.svg (animated pulse)

## FONTS (from project brief — loaded via CDN in index.html)
# Primary:  Samsung Sans  → https://fonts.cdnfonts.com/css/samsung-sans-4
#           font-family: 'Samsung Sans', sans-serif
#           Use: Headings, navigation, dashboard metrics, brand text
# Secondary: Open Sans   → https://fonts.cdnfonts.com/css/open-sans
#           font-family: 'Open Sans', sans-serif
#           Use: Body text, form labels, descriptions, table content
#           font-family: 'Open Sans Light', sans-serif
#           Use: Subtle labels, timestamps, secondary metadata
