package com.portfolio.grcportfolio.service;

import com.portfolio.grcportfolio.model.site.AboutContent;
import com.portfolio.grcportfolio.model.site.BackgroundContent;
import com.portfolio.grcportfolio.model.site.BackgroundContent.BackgroundCard;
import com.portfolio.grcportfolio.model.site.BackgroundContent.BackgroundEntry;
import com.portfolio.grcportfolio.model.site.ButtonSpec;
import com.portfolio.grcportfolio.model.site.ContactContent;
import com.portfolio.grcportfolio.model.site.DesignTokens;
import com.portfolio.grcportfolio.model.site.FooterSettings;
import com.portfolio.grcportfolio.model.site.HeaderSettings;
import com.portfolio.grcportfolio.model.site.HeroContent;
import com.portfolio.grcportfolio.model.site.NavItem;
import com.portfolio.grcportfolio.model.site.ProjectsSection;
import com.portfolio.grcportfolio.model.site.SiteContent;
import com.portfolio.grcportfolio.model.site.SiteSection;
import com.portfolio.grcportfolio.model.site.SiteSectionType;
import com.portfolio.grcportfolio.model.site.SiteSeo;
import com.portfolio.grcportfolio.model.site.SkillsContent;
import com.portfolio.grcportfolio.model.site.SkillsContent.SkillGroup;
import com.portfolio.grcportfolio.model.site.SkillsContent.SkillItem;
import java.util.ArrayList;
import java.util.List;

/**
 * Default website content: a verbatim migration of the pre-Phase-6 homepage
 * copy (hero, projects, skills, background, contact, footer). No content is
 * invented — the owner edits or replaces everything from the Website Builder.
 */
public final class SiteDefaults {

    private SiteDefaults() {}

    public static SiteContent createDefault() {
        SiteContent content = new SiteContent();
        content.setSeo(defaultSeo());
        content.setHeader(defaultHeader());
        content.setSections(defaultSections());
        content.setFooter(defaultFooter());
        content.setDesign(new DesignTokens());
        return content;
    }

    private static SiteSeo defaultSeo() {
        SiteSeo seo = new SiteSeo();
        seo.setTitle("GRC Analyst Portfolio — JOHN MISHAEL C. PEREZ");
        seo.setDescription("An entry-level, AI-assisted GRC practitioner building foundational skills in "
                + "information security risk assessment, ISO/IEC 27001:2022 reference study, and clear "
                + "security documentation through simulated portfolio projects and homelabs.");
        return seo;
    }

    private static HeaderSettings defaultHeader() {
        HeaderSettings header = new HeaderSettings();
        header.setBrandText("GRC PORTFOLIO");
        header.setTagline("Governance. Risk. Compliance.");
        header.setShowTagline(true);
        header.setShowYear(true);
        List<NavItem> nav = new ArrayList<>();
        nav.add(new NavItem("nav-home", "Home", "#home", true));
        nav.add(new NavItem("nav-projects", "Projects", "#projects", true));
        nav.add(new NavItem("nav-skills", "Skills", "#skills", true));
        nav.add(new NavItem("nav-background", "Background", "#background", true));
        nav.add(new NavItem("nav-contact", "Contact", "#contact", true));
        header.setNav(nav);
        return header;
    }

    private static List<SiteSection> defaultSections() {
        List<SiteSection> sections = new ArrayList<>();
        sections.add(heroSection());
        sections.add(projectsSection());
        sections.add(skillsSection());
        sections.add(backgroundSection());
        sections.add(contactSection());
        return sections;
    }

    private static SiteSection heroSection() {
        SiteSection s = new SiteSection();
        s.setId("home");
        s.setType(SiteSectionType.HERO);
        s.setLabel("Hero");
        s.setLayout("editorial");
        s.setBackgroundToken("background");
        s.setTextAlign("left");

        HeroContent h = new HeroContent();
        h.setDocId("DOC-ID // GRC-ID-2026");
        h.setEyebrow("AI-ASSISTED GRC ANALYST");
        h.setDisplayLine1("GRC ANALYST");
        h.setDisplayLine2("PORTFOLIO");
        h.setSrHeading("GRC Analyst Portfolio");
        h.setIntro("An entry-level, AI-assisted GRC practitioner building foundational skills in "
                + "information security risk assessment, ISO/IEC 27001:2022 reference study, and clear "
                + "security documentation through simulated portfolio projects and homelabs.");
        h.setPrimaryButton(new ButtonSpec("VIEW PROJECTS", "#projects"));
        h.setPresentedBy("JOHN MISHAEL C. PEREZ");
        s.setHero(h);
        return s;
    }

    private static SiteSection projectsSection() {
        SiteSection s = new SiteSection();
        s.setId("projects");
        s.setType(SiteSectionType.PROJECTS);
        s.setLabel("Projects & Labs");
        s.setBackgroundToken("background");

        ProjectsSection p = new ProjectsSection();
        p.setEyebrow("01 // PROJECTS & LABS");
        p.setHeading("Projects & Labs");
        p.setDescription("Personal simulated GRC projects and homelabs. Click a card to open the project "
                + "folder or file in Google Drive.");
        p.setNoteHeading("Note");
        p.setNoteText("These are personal, simulated GRC exercises and homelabs. Each card opens the "
                + "corresponding Google Drive folder or file in a new tab. No client engagements or formal "
                + "audits are represented.");
        p.setEmptyText("No published projects yet. Check back soon.");
        p.setColumns(3);
        s.setProjects(p);
        return s;
    }

    private static SiteSection skillsSection() {
        SiteSection s = new SiteSection();
        s.setId("skills");
        s.setType(SiteSectionType.SKILLS);
        s.setLabel("Skills & Frameworks");
        s.setBackgroundToken("background");

        SkillsContent k = new SkillsContent();
        k.setEyebrow("02 // CAPABILITIES MATRIX");
        k.setTitle("Skills & Frameworks");
        k.setShowLegend(true);

        SkillGroup frameworks = new SkillGroup();
        frameworks.setId("grp-frameworks");
        frameworks.setCode("01");
        frameworks.setName("GRC Frameworks");
        frameworks.setDisplay("rows");
        frameworks.getItems().add(new SkillItem("ISO/IEC 27001:2022 (reference study)", "LEARNING"));
        frameworks.getItems().add(new SkillItem("NIST CSF 2.0", "PLANNED"));

        SkillGroup compliance = new SkillGroup();
        compliance.setId("grp-compliance");
        compliance.setCode("07");
        compliance.setName("Risk & Compliance");
        compliance.setDisplay("chips");
        compliance.getItems().add(new SkillItem("Risk Assessment", "LEARNING"));
        compliance.getItems().add(new SkillItem("Risk Register Development", "FAMILIAR"));
        compliance.getItems().add(new SkillItem("Risk Treatment Planning", "FAMILIAR"));
        compliance.getItems().add(new SkillItem("Qualitative Risk Scoring", "FAMILIAR"));
        compliance.getItems().add(new SkillItem("Control Mapping", "LEARNING"));
        compliance.getItems().add(new SkillItem("Gap Assessment", "LEARNING"));
        compliance.getItems().add(new SkillItem("Policy Documentation", "LEARNING"));

        SkillGroup tools = new SkillGroup();
        tools.setId("grp-tools");
        tools.setCode("04");
        tools.setName("Technical & Productivity Tools");
        tools.setDisplay("chips");
        tools.getItems().add(new SkillItem("Spreadsheets", "APPLIED"));
        tools.getItems().add(new SkillItem("Documentation Tools", "APPLIED"));
        tools.getItems().add(new SkillItem("AI-Assisted Research & Documentation", "APPLIED"));
        tools.getItems().add(new SkillItem("Ticketing Systems", "LEARNING"));

        SkillGroup ai = new SkillGroup();
        ai.setId("grp-ai");
        ai.setCode("03");
        ai.setName("AI Governance");
        ai.setDisplay("chips");
        ai.getItems().add(new SkillItem("AI Governance Concepts", "LEARNING"));
        ai.getItems().add(new SkillItem("AI Risk Awareness", "LEARNING"));
        ai.getItems().add(new SkillItem("Responsible AI Documentation", "LEARNING"));

        k.getGroups().add(frameworks);
        k.getGroups().add(compliance);
        k.getGroups().add(tools);
        k.getGroups().add(ai);
        s.setSkills(k);
        return s;
    }

    private static SiteSection backgroundSection() {
        SiteSection s = new SiteSection();
        s.setId("background");
        s.setType(SiteSectionType.BACKGROUND);
        s.setLabel("Background");
        s.setBackgroundToken("background");

        BackgroundContent bg = new BackgroundContent();
        bg.setEyebrow("03 // FOUNDATION & TRAINING");
        bg.setTitle("Background, Labs & Credentials");

        BackgroundCard a = new BackgroundCard();
        a.setId("bg-card-background");
        a.setBadge("A.");
        a.setTitle("Background");
        a.setIcon("school");
        a.setStyle("stacked");
        a.getEntries().add(entry("Learning Focus", "Self-directed GRC study",
                "Independent study — no formal GRC degree or certification yet.", null));
        a.getEntries().add(entry("Topics Studied", "",
                "ISO/IEC 27001:2022 reference structure, qualitative risk assessment, risk treatment "
                        + "concepts, security documentation, AI-assisted drafting and review.", null));
        a.getEntries().add(entry("Transferable Experience", "",
                "Structured documentation, technical troubleshooting, and analytical writing demonstrated "
                        + "through simulated portfolio projects.", null));

        BackgroundCard b = new BackgroundCard();
        b.setId("bg-card-labs");
        b.setBadge("B.");
        b.setTitle("Documentation Labs");
        b.setIcon("science");
        b.setStyle("list");
        b.getEntries().add(entry("", "Simulated Risk Register Development",
                "Qualitative 5x5 assessment for fictional small e-commerce business", "LAB"));
        b.getEntries().add(entry("", "ISO/IEC 27001:2022 Reference Study",
                "Annex A control themes used as reference only", "LAB"));
        b.getEntries().add(entry("", "Documentation & Decision Notes",
                "Assumptions, limitations, trade-offs, AI-assisted workflow disclosure", "LAB"));

        BackgroundCard c = new BackgroundCard();
        c.setId("bg-card-credentials");
        c.setBadge("C.");
        c.setTitle("Credentials");
        c.setIcon("verified");
        c.setStyle("list");
        c.getEntries().add(entry("", "Formal Certifications", "None yet", "None yet"));
        c.getEntries().add(entry("", "Currently Developing",
                "Entry-level GRC portfolio and simulated risk register", "In progress"));
        c.getEntries().add(entry("", "Training / Coursework",
                "Self-directed study; no formal certification claimed", "Self-study"));

        bg.getCards().add(a);
        bg.getCards().add(b);
        bg.getCards().add(c);
        s.setBackground(bg);
        return s;
    }

    private static BackgroundEntry entry(String label, String heading, String body, String badge) {
        BackgroundEntry e = new BackgroundEntry();
        e.setLabel(label);
        e.setHeading(heading);
        e.setBody(body);
        e.setBadge(badge);
        return e;
    }

    private static SiteSection contactSection() {
        SiteSection s = new SiteSection();
        s.setId("contact");
        s.setType(SiteSectionType.CONTACT);
        s.setLabel("Contact");
        s.setBackgroundToken("background");

        ContactContent c = new ContactContent();
        c.setEyebrow("04 // CONNECT");
        c.setTitle("Resume & Contact");
        c.setIntro("Available for entry-level GRC Analyst, Risk & Compliance Associate, and Security "
                + "Documentation roles.");
        c.setEmail("johnmishaelperez@gmail.com");
        c.setGithubUrl("https://github.com/JohnMishael-Perez");
        c.setShowIntro(true);
        c.setShowForm(true);
        c.setFormTitle("Send a Message");
        c.setFormSubtitle("Direct inquiry form for recruiters and hiring managers.");
        c.setFormNameLabel("Your Name");
        c.setFormNamePlaceholder("Jane Recruiter");
        c.setFormEmailLabel("Email Address");
        c.setFormEmailPlaceholder("recruiter@company.com");
        c.setFormMessageLabel("Message");
        c.setFormMessagePlaceholder("Role details, interview availability, or project questions...");
        c.setFormButtonLabel("Send Inquiry");
        s.setContact(c);
        return s;
    }

    private static FooterSettings defaultFooter() {
        FooterSettings f = new FooterSettings();
        f.setBrandText("JOHN MISHAEL C. PEREZ — GRC ANALYST PORTFOLIO");
        f.setTagline("GOVERNANCE · RISK · COMPLIANCE");
        f.setBackgroundToken("background");
        f.setVisible(true);
        f.setShowYear(true);
        f.setShowTagline(true);
        f.setShowLinks(true);
        return f;
    }
}
