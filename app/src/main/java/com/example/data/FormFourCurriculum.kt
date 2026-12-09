package com.example.data

import com.example.model.FlashcardItem
import com.example.model.FormLevel
import com.example.model.HistoryChapter
import com.example.model.QuizQuestion
import com.example.model.StudySection
import com.example.model.TimelineEvent

object FormFourCurriculum {

    val chapters: List<HistoryChapter> = listOf(
        HistoryChapter(
            id = "f4_ch1",
            number = 1,
            formLevel = FormLevel.FORM_FOUR,
            title = "World Wars (WWI & WWII)",
            eraLabel = "1914 – 1945",
            overview = "Causes, major theatres, peace settlements, and global political & economic consequences of the First and Second World Wars.",
            readingMinutes = 8,
            sections = listOf(
                StudySection(
                    heading = "First World War (1914–1918)",
                    summary = "Triggered by the assassination of Archduke Franz Ferdinand in Sarajevo amid rigid European alliance systems.",
                    keyPoints = listOf(
                        "Long-Term Causes (M.A.I.N.): Militarism, Alliances (Triple Entente vs. Triple Alliance), Imperialism, and Nationalism in the Balkans.",
                        "Course: Trench warfare on the Western Front, US entry in 1917 after the Zimmermann Telegram and unrestricted submarine warfare, Russian withdrawal.",
                        "Treaty of Versailles (1919): Forced Germany to accept war guilt (Article 231), pay heavy reparations, lose colonies/territory, and drastically cut its military.",
                        "League of Nations (1920): First global peacekeeping body, weakened by US absence and lack of a standing army."
                    )
                ),
                StudySection(
                    heading = "Second World War (1939–1945)",
                    summary = "Erupted when Nazi Germany invaded Poland on 1 September 1939 after failed appeasement policies.",
                    keyPoints = listOf(
                        "Causes: Harshness of Versailles, rise of dictators (Hitler, Mussolini), failure of the League of Nations, Great Depression, and Appeasement at Munich (1938).",
                        "Turning Points: Battle of Britain (1940), Pearl Harbor bringing the USA into the war (1941), Battle of Stalingrad (1942–43), D-Day Normandy landings (1944).",
                        "End & Impact: Atomic bombings of Hiroshima and Nagasaki (Aug 1945); creation of the United Nations; rise of USA and USSR as superpowers; rapid African decolonization."
                    )
                )
            ),
            keyFigures = listOf("Woodrow Wilson", "Adolf Hitler", "Winston Churchill", "Franklin D. Roosevelt"),
            examTips = listOf(
                "Use the acronym M.A.I.N. for WWI long-term causes, and link Versailles grievances directly to WWII causes."
            )
        ),
        HistoryChapter(
            id = "f4_ch2",
            number = 2,
            formLevel = FormLevel.FORM_FOUR,
            title = "International Relations & The Cold War",
            eraLabel = "1945 – 1991",
            overview = "Structure and role of the United Nations, Commonwealth, Non-Aligned Movement, and ideological rivalry of the Cold War.",
            readingMinutes = 7,
            sections = listOf(
                StudySection(
                    heading = "The United Nations (1945)",
                    summary = "Founded in San Francisco to maintain international peace, human rights, and socio-economic cooperation.",
                    keyPoints = listOf(
                        "Six Main Organs: General Assembly, Security Council (5 permanent veto members: USA, UK, France, Russia, China), Secretariat, ICJ (The Hague), ECOSOC, Trusteeship Council.",
                        "Achievements: Peacekeeping missions, Universal Declaration of Human Rights (1948), decolonization support, WHO/UNICEF/UNESCO relief.",
                        "Challenges: Security Council veto paralysis, inadequate funding, and national sovereignty disputes."
                    )
                ),
                StudySection(
                    heading = "Commonwealth & Non-Aligned Movement (NAM)",
                    summary = "Multilateral blocs fostering post-colonial cooperation and independence from superpower rivalries.",
                    keyPoints = listOf(
                        "Commonwealth: Voluntary association of former British territories promoting democracy, trade, and education.",
                        "Non-Aligned Movement (1961 Belgrade): Led by Nehru, Tito, Nasser, and Nkrumah; refused to join either NATO or the Warsaw Pact."
                    )
                ),
                StudySection(
                    heading = "The Cold War (1947–1991)",
                    summary = "Ideological, economic, and proxy confrontation between capitalist USA (NATO) and communist USSR (Warsaw Pact).",
                    keyPoints = listOf(
                        "Flashpoints: Berlin Airlift (1948–49), Korean War, Cuban Missile Crisis (1962), Vietnam War, and African proxy conflicts (Angola, Congo).",
                        "Collapse of Cold War: Gorbachev's Glasnost & Perestroika reforms, fall of the Berlin Wall (1989), and dissolution of the USSR (1991)."
                    )
                )
            ),
            keyFigures = listOf("Kofi Annan", "Jawaharlal Nehru", "Mikhail Gorbachev", "John F. Kennedy"),
            examTips = listOf(
                "Always name the 5 permanent UN Security Council members and explain how the veto power limits UN action."
            )
        ),
        HistoryChapter(
            id = "f4_ch3",
            number = 3,
            formLevel = FormLevel.FORM_FOUR,
            title = "Co-operation in Africa",
            eraLabel = "1900 – Present",
            overview = "Evolution of Pan-Africanism from diaspora conferences to the Organization of African Unity (OAU), African Union (AU), EAC, ECOWAS, and COMESA.",
            readingMinutes = 7,
            sections = listOf(
                StudySection(
                    heading = "Pan-Africanism & OAU to African Union",
                    summary = "A continental movement championing African dignity, liberation, and economic integration.",
                    keyPoints = listOf(
                        "Pioneers: W.E.B. Du Bois, Marcus Garvey, George Padmore, Kwame Nkrumah, and Jomo Kenyatta.",
                        "OAU (1963, Addis Ababa): Supported liberation movements and decolonization, though hampered by non-interference in internal affairs.",
                        "African Union (2002, Durban): Replaced OAU with stronger organs—AU Assembly, Pan-African Parliament, Peace & Security Council, and NEPAD."
                    )
                ),
                StudySection(
                    heading = "Regional Economic Blocs",
                    summary = "Sub-regional integration promotes free trade, shared infrastructure, and regional stability.",
                    keyPoints = listOf(
                        "East African Community (EAC): Founded 1967, collapsed 1977, revived 1999/2001; promotes customs union, common market, and free movement.",
                        "ECOWAS (1975): West African economic & peacekeeping bloc (ECOMOG).",
                        "COMESA (1994): Largest African free-trade area spanning Eastern and Southern Africa."
                    )
                )
            ),
            keyFigures = listOf("W.E.B. Du Bois", "Marcus Garvey", "Haile Selassie", "Julius Nyerere"),
            examTips = listOf(
                "Be able to explain why the original EAC collapsed in 1977 and what distinguishes the AU from the old OAU."
            )
        ),
        HistoryChapter(
            id = "f4_ch4",
            number = 4,
            formLevel = FormLevel.FORM_FOUR,
            title = "National Philosophies of Kenya",
            eraLabel = "1963 – Present",
            overview = "Guiding developmental ideologies since independence: African Socialism, Harambee, and Nyayoism.",
            readingMinutes = 5,
            sections = listOf(
                StudySection(
                    heading = "African Socialism (1965)",
                    summary = "Outlined in Sessional Paper No. 10 of 1965 as a middle path between Western capitalism and Soviet communism.",
                    keyPoints = listOf(
                        "Core Principles: Political democracy, mutual social responsibility, mixed economy (public & private ownership), and progressive taxation.",
                        "Impact: Promoted cooperative societies, Africanization of the civil service and commerce, and expansion of social services."
                    )
                ),
                StudySection(
                    heading = "Harambee & Nyayoism",
                    summary = "Civic mottos mobilizing community self-help and national cohesion.",
                    keyPoints = listOf(
                        "Harambee ('Pulling Together'): Spearheaded by Jomo Kenyatta; built hundreds of community schools, dispensaries, cattle dips, and roads.",
                        "Nyayoism ('Peace, Love and Unity'): Introduced by Daniel arap Moi (1978); emphasized environmental conservation (gabions/tree planting), education, and care for the vulnerable."
                    )
                )
            ),
            keyFigures = listOf("Jomo Kenyatta", "Tom Mboya", "Daniel arap Moi"),
            examTips = listOf(
                "Link Sessional Paper No. 10 directly to African Socialism and list both achievements and challenges (such as corruption in Harambee fundraisers)."
            )
        ),
        HistoryChapter(
            id = "f4_ch5",
            number = 5,
            formLevel = FormLevel.FORM_FOUR,
            title = "Post-Independence Developments in Kenya",
            eraLabel = "1963 – Present",
            overview = "Political shifts from one-party rule to multi-party democracy and the 2010 Constitution, alongside economic and educational transformations.",
            readingMinutes = 7,
            sections = listOf(
                StudySection(
                    heading = "Political & Constitutional Evolution",
                    summary = "Kenya evolved from a de facto and de jure one-party state to a vibrant constitutional multi-party republic.",
                    keyPoints = listOf(
                        "1964–1982: Abolition of Majimbo, KADU dissolution, and Section 2A (1982) making Kenya a one-party state by law.",
                        "Return of Multi-Partyism (1991): Domestic pressure (Saba Saba 1990) and donor conditions forced repeal of Section 2A.",
                        "2010 Constitution: Expanded Bill of Rights, independent commissions, two-tier devolved government, and presidential term/vetting checks."
                    )
                ),
                StudySection(
                    heading = "Economic, Land & Social Shifts",
                    summary = "Diversification through agriculture, tourism, industrialization, and education reforms.",
                    keyPoints = listOf(
                        "Land Reforms: Million Acre Scheme resettled landless Kenyans on former settler estates.",
                        "Education Milestones: Ominde Commission (1964), 8-4-4 system (1985), Free Primary Education (2003), and Competency-Based Curriculum (CBC).",
                        "Vision 2030: Long-term blueprint built on Economic, Social, and Political pillars."
                    )
                )
            ),
            keyFigures = listOf("Mwai Kibaki", "Kenneth Matiba", "Charles Rubia", "Raila Odinga"),
            examTips = listOf(
                "Note the difference between 1982 (insertion of Section 2A) and December 1991 (repeal of Section 2A)."
            )
        ),
        HistoryChapter(
            id = "f4_ch6",
            number = 6,
            formLevel = FormLevel.FORM_FOUR,
            title = "Devolved Government in Kenya",
            eraLabel = "2010 Constitution",
            overview = "Objectives, structure, functions, revenue sources, and intergovernmental relations of Kenya's 47 County Governments.",
            readingMinutes = 6,
            sections = listOf(
                StudySection(
                    heading = "Objectives & Structure of Devolution",
                    summary = "Transfers political power, resources, and service delivery closer to citizens across 47 counties.",
                    keyPoints = listOf(
                        "Objectives: Promote democratic accountability, national unity through diversity, self-governance, and equitable resource sharing.",
                        "County Executive: Led by the Governor, Deputy Governor, and County Executive Committee Members (CECs).",
                        "County Assembly: Elected MCAs, nominated special-seat members, and the County Speaker; enacts county legislation and oversees the Governor."
                    )
                ),
                StudySection(
                    heading = "Functions & Challenges of Counties",
                    summary = "Clear division between devolved services and national functions.",
                    keyPoints = listOf(
                        "County Functions: County health services, pre-primary education, village polytechnics, local agriculture, county roads, refuse collection, and trade licensing.",
                        "Challenges: Delayed Treasury disbursements, wage-bill pressures, duplication of roles, and corruption."
                    )
                )
            ),
            keyFigures = listOf("County Governor", "County Speaker", "Council of Governors"),
            examTips = listOf(
                "Never confuse National functions (foreign affairs, defence, university education) with County functions (pre-primary education, local clinics)."
            )
        ),
        HistoryChapter(
            id = "f4_ch7",
            number = 7,
            formLevel = FormLevel.FORM_FOUR,
            title = "Public Revenue & Expenditure",
            eraLabel = "Public Finance",
            overview = "How the national and county governments raise funds, prepare the annual budget, and audit public spending.",
            readingMinutes = 6,
            sections = listOf(
                StudySection(
                    heading = "Sources of Public Revenue & Budget",
                    summary = "Taxation, grants, and loans fund recurrent and development expenditure.",
                    keyPoints = listOf(
                        "Direct Taxes: Income tax (PAYE), corporate tax, capital gains tax.",
                        "Indirect Taxes: Value Added Tax (VAT), excise duty, customs/import duties.",
                        "Budget Types: Recurrent expenditure (salaries, maintenance) vs. Development expenditure (roads, dams, hospitals)."
                    )
                ),
                StudySection(
                    heading = "Constitutional Financial Watchdogs",
                    summary = "Independent offices safeguard taxpayers against misappropriation.",
                    keyPoints = listOf(
                        "Commission on Revenue Allocation (CRA): Recommends equitable sharing formula (at least 15% of national revenue to counties) and manages the Equalization Fund.",
                        "Controller of Budget: Approves withdrawals from public funds (Consolidated Fund & County Revenue Funds).",
                        "Auditor-General: Audits all national and county accounts within six months of each financial year."
                    )
                )
            ),
            keyFigures = listOf("Cabinet Secretary for National Treasury", "Controller of Budget", "Auditor-General"),
            examTips = listOf(
                "Distinguish carefully between the Controller of Budget (authorizes spending before withdrawal) and the Auditor-General (audits accounts after spending)."
            )
        ),
        HistoryChapter(
            id = "f4_ch8",
            number = 8,
            formLevel = FormLevel.FORM_FOUR,
            title = "Governments in USA, Britain & India",
            eraLabel = "Comparative Civics",
            overview = "Electoral processes, legislative structures, and executive powers in the United States, the United Kingdom, and India.",
            readingMinutes = 8,
            sections = listOf(
                StudySection(
                    heading = "United States of America (Federal Presidential)",
                    summary = "Written 1787 constitution dividing power between the federal government and 50 states.",
                    keyPoints = listOf(
                        "Electoral College: Citizens vote for state electors (538 total; 270 needed to win the presidency).",
                        "Congress: Bicameral—House of Representatives (435) and Senate (100, two per state).",
                        "Separation of Powers: President is Head of State & Government, serves max two 4-year terms, and is checked by Congress and the Supreme Court."
                    )
                ),
                StudySection(
                    heading = "United Kingdom (Constitutional Monarchy)",
                    summary = "Unwritten/uncodified constitution grounded in Parliamentary Supremacy.",
                    keyPoints = listOf(
                        "Monarch vs. Prime Minister: King/Queen is ceremonial Head of State; Prime Minister (leader of majority party in Commons) is Head of Government.",
                        "Parliament: House of Commons (650 elected MPs) and House of Lords (appointed/hereditary peers)."
                    )
                ),
                StudySection(
                    heading = "India (Federal Parliamentary Republic)",
                    summary = "World's largest democracy with a written constitution blending federalism and parliamentary rule.",
                    keyPoints = listOf(
                        "Executive: Ceremonial President elected by electoral college; Prime Minister wields real executive authority.",
                        "Parliament: Lok Sabha (House of the People, 543+ directly elected) and Rajya Sabha (Council of States)."
                    )
                )
            ),
            keyFigures = listOf("US President & Congress", "UK Prime Minister", "Indian Lok Sabha"),
            examTips = listOf(
                "Compare USA (Presidential, written constitution) vs. Britain (Parliamentary, uncodified constitution) vs. India (Parliamentary Republic)."
            )
        )
    )

    val flashcards: List<FlashcardItem> = listOf(
        FlashcardItem(
            id = "fc_f4_1",
            chapterId = "f4_ch1",
            formLevel = FormLevel.FORM_FOUR,
            front = "What does the acronym M.A.I.N. stand for in the causes of World War I?",
            back = "Militarism, Alliances (Triple Entente & Triple Alliance), Imperialism, and Nationalism.",
            hint = "Long-term structural causes before 1914"
        ),
        FlashcardItem(
            id = "fc_f4_2",
            chapterId = "f4_ch2",
            formLevel = FormLevel.FORM_FOUR,
            front = "Name the five permanent members of the UN Security Council who hold veto power.",
            back = "United States, United Kingdom, France, Russia, and China.",
            hint = "P5 victorious WWII Allied powers"
        ),
        FlashcardItem(
            id = "fc_f4_3",
            chapterId = "f4_ch3",
            formLevel = FormLevel.FORM_FOUR,
            front = "When and where was the African Union (AU) formally launched to replace the OAU?",
            back = "July 2002 in Durban, South Africa (following the 1999 Sirte Declaration).",
            hint = "Replaced the 1963 Organization of African Unity"
        ),
        FlashcardItem(
            id = "fc_f4_4",
            chapterId = "f4_ch4",
            formLevel = FormLevel.FORM_FOUR,
            front = "Which document officially articulated Kenya's African Socialism philosophy in 1965?",
            back = "Sessional Paper No. 10 of 1965 ('African Socialism and Its Application to Planning in Kenya').",
            hint = "Drafted largely under Tom Mboya's ministry"
        ),
        FlashcardItem(
            id = "fc_f4_5",
            chapterId = "f4_ch5",
            formLevel = FormLevel.FORM_FOUR,
            front = "What was the significance of repealing Section 2A of Kenya's Constitution in December 1991?",
            back = "It ended the de jure one-party state (imposed in 1982) and restored multi-party democracy.",
            hint = "Preceded the 1992 general elections"
        ),
        FlashcardItem(
            id = "fc_f4_6",
            chapterId = "f4_ch6",
            formLevel = FormLevel.FORM_FOUR,
            front = "What is the purpose of the Equalization Fund under Kenya's devolved system?",
            back = "0.5% of national revenue set aside to provide basic services (water, roads, health, electricity) to marginalized areas so they catch up with the rest of the nation.",
            hint = "Article 204 of the 2010 Constitution"
        ),
        FlashcardItem(
            id = "fc_f4_7",
            chapterId = "f4_ch7",
            formLevel = FormLevel.FORM_FOUR,
            front = "How does the Controller of Budget differ from the Auditor-General?",
            back = "The Controller of Budget approves withdrawals from public funds BEFORE money is spent; the Auditor-General examines accounts AFTER money is spent to verify proper use.",
            hint = "Ex-ante approval vs. ex-post audit"
        ),
        FlashcardItem(
            id = "fc_f4_8",
            chapterId = "f4_ch8",
            formLevel = FormLevel.FORM_FOUR,
            front = "How many Electoral College votes are required to win the US Presidency?",
            back = "At least 270 out of 538 total Electoral College votes.",
            hint = "Simple majority of 538"
        )
    )

    val quizzes: List<QuizQuestion> = listOf(
        QuizQuestion(
            id = "q_f4_1",
            chapterId = "f4_ch1",
            formLevel = FormLevel.FORM_FOUR,
            question = "Which immediate event sparked the outbreak of the First World War in 1914?",
            options = listOf(
                "German invasion of Poland",
                "Assassination of Archduke Franz Ferdinand in Sarajevo",
                "Sinking of the RMS Lusitania",
                "Signing of the Treaty of Versailles"
            ),
            correctIndex = 1,
            explanation = "Gavrilo Princip assassinated Austro-Hungarian Archduke Franz Ferdinand on 28 June 1914, triggering the alliance cascade."
        ),
        QuizQuestion(
            id = "q_f4_2",
            chapterId = "f4_ch1",
            formLevel = FormLevel.FORM_FOUR,
            question = "Which event brought the United States directly into World War II in December 1941?",
            options = listOf(
                "Battle of Britain",
                "Munich Conference",
                "Japanese attack on Pearl Harbor",
                "Invasion of Normandy"
            ),
            correctIndex = 2,
            explanation = "Japan attacked the US Pacific Fleet at Pearl Harbor on 7 December 1941, prompting US declarations of war."
        ),
        QuizQuestion(
            id = "q_f4_3",
            chapterId = "f4_ch2",
            formLevel = FormLevel.FORM_FOUR,
            question = "Which United Nations organ serves as its principal judicial body in The Hague?",
            options = listOf(
                "Trusteeship Council",
                "Economic and Social Council (ECOSOC)",
                "International Court of Justice (ICJ)",
                "UN Secretariat"
            ),
            correctIndex = 2,
            explanation = "The International Court of Justice (ICJ), seated in The Hague, Netherlands, settles legal disputes between states."
        ),
        QuizQuestion(
            id = "q_f4_4",
            chapterId = "f4_ch2",
            formLevel = FormLevel.FORM_FOUR,
            question = "What was the main principle of the Non-Aligned Movement (NAM) formed in 1961?",
            options = listOf(
                "Establishing a single world currency",
                "Remaining neutral from both the Western (NATO) and Eastern (Warsaw Pact) Cold War blocs",
                "Creating a unified military force under the USSR",
                "Ending membership in the United Nations"
            ),
            correctIndex = 1,
            explanation = "NAM members avoided military alliances with either Cold War superpower while advocating peaceful coexistence and decolonization."
        ),
        QuizQuestion(
            id = "q_f4_5",
            chapterId = "f4_ch3",
            formLevel = FormLevel.FORM_FOUR,
            question = "In which year was the Organization of African Unity (OAU) founded in Addis Ababa?",
            options = listOf("1945", "1957", "1963", "2002"),
            correctIndex = 2,
            explanation = "Thirty-two independent African states signed the OAU Charter in Addis Ababa, Ethiopia, on 25 May 1963."
        ),
        QuizQuestion(
            id = "q_f4_6",
            chapterId = "f4_ch4",
            formLevel = FormLevel.FORM_FOUR,
            question = "What are the three pillars of the Nyayo philosophy introduced in Kenya in 1978?",
            options = listOf(
                "Justice, Equality, Liberty",
                "Peace, Love, and Unity",
                "Faith, Work, and Progress",
                "Order, Discipline, and Growth"
            ),
            correctIndex = 1,
            explanation = "President Daniel arap Moi popularized Nyayoism grounded in the principles of Peace, Love, and Unity."
        ),
        QuizQuestion(
            id = "q_f4_7",
            chapterId = "f4_ch6",
            formLevel = FormLevel.FORM_FOUR,
            question = "Which of the following is a function exclusively of Kenya's County Governments rather than the National Government?",
            options = listOf(
                "Foreign affairs and international trade",
                "National defence and currency policy",
                "Pre-primary education, county health facilities, and local refuse collection",
                "University education and immigration"
            ),
            correctIndex = 2,
            explanation = "Under the Fourth Schedule of the 2010 Constitution, pre-primary education, county health clinics, and local sanitation are devolved to counties."
        ),
        QuizQuestion(
            id = "q_f4_8",
            chapterId = "f4_ch7",
            formLevel = FormLevel.FORM_FOUR,
            question = "What is the minimum percentage of national revenue that must be allocated equitably to County Governments each financial year?",
            options = listOf("5%", "10%", "15%", "35%"),
            correctIndex = 2,
            explanation = "Article 203(2) of the Constitution stipulates that County Governments receive not less than 15% of all revenue collected by the National Government."
        ),
        QuizQuestion(
            id = "q_f4_9",
            chapterId = "f4_ch8",
            formLevel = FormLevel.FORM_FOUR,
            question = "Which chamber of the British Parliament holds supreme legislative power and directly determines who becomes Prime Minister?",
            options = listOf(
                "House of Lords",
                "House of Commons",
                "Privy Council",
                "Rajya Sabha"
            ),
            correctIndex = 1,
            explanation = "The Prime Minister is the leader of the party commanding a majority in the elected House of Commons."
        )
    )

    val timelineEvents: List<TimelineEvent> = listOf(
        TimelineEvent("tl_f4_1", "1914–1918", 1914, "First World War", "Global conflict ending with German defeat and the Treaty of Versailles (1919).", FormLevel.FORM_FOUR, "f4_ch1"),
        TimelineEvent("tl_f4_2", "1939–1945", 1939, "Second World War", "Axis vs. Allies; triggers nuclear age, UN creation, and wave of decolonization.", FormLevel.FORM_FOUR, "f4_ch1"),
        TimelineEvent("tl_f4_3", "1945", 1945, "United Nations Founded", "50 countries sign the UN Charter in San Francisco to prevent future global wars.", FormLevel.FORM_FOUR, "f4_ch2"),
        TimelineEvent("tl_f4_4", "1961", 1961, "Non-Aligned Movement Launch", "First NAM Summit in Belgrade rejects alignment with Cold War superpowers.", FormLevel.FORM_FOUR, "f4_ch2"),
        TimelineEvent("tl_f4_5", "1963", 1963, "OAU Established", "African leaders establish the Organization of African Unity in Addis Ababa.", FormLevel.FORM_FOUR, "f4_ch3"),
        TimelineEvent("tl_f4_6", "1965", 1965, "Sessional Paper No. 10", "Kenya adopts African Socialism as its founding economic blueprint.", FormLevel.FORM_FOUR, "f4_ch4"),
        TimelineEvent("tl_f4_7", "1991", 1991, "Repeal of Section 2A", "Kenya restores multi-party politics; USSR dissolves ending the Cold War.", FormLevel.FORM_FOUR, "f4_ch5"),
        TimelineEvent("tl_f4_8", "2002", 2002, "African Union Launched", "AU succeeds OAU in Durban with peace, security, and economic integration mandate.", FormLevel.FORM_FOUR, "f4_ch3"),
        TimelineEvent("tl_f4_9", "2010", 2010, "Kenya's 2010 Constitution", "Promulgated on 27 August 2010, introducing 47 devolved counties and expanded rights.", FormLevel.FORM_FOUR, "f4_ch6")
    )
}
