import os
from pathlib import Path

repo_root = Path(r"D:\App Factory\apps\cine-slate")
fastlane_dir = repo_root / "fastlane" / "metadata" / "android"

# Mapping non-English locales to native translations
# locales: es-ES, pt-BR, fr-FR, de-DE, it-IT, ja-JP, ko-KR, zh-CN, hi-IN, id, tr-TR, ar

METADATA = {
    "es-ES": {
        "title": "CineSlate: Lista y Pizarra",
        "short_desc": "Lista de planos offline, pizarra digital, calculadora FoV y teleprónter.",
        "full_desc": """CineSlate es la suite de producción cinematográfica definitiva con funcionamiento 100% offline, diseñada para equipos independientes, directores, primeros asistentes, directores de fotografía y creadores en solitario.

CARACTERÍSTICAS PRINCIPALES:
- Portapapeles de Campo Dividido: Organiza escenas, tamaños de plano, distancias focales, movimientos de cámara y duraciones estimadas. Reordena planos, realiza un seguimiento del progreso y exporta listas limpias en CSV.
- Pizarra Digital y Claqueta SMPTE: Varillas articuladas animadas con chasquido háptico, destello de sincronización óptica de 1 fotograma, pulso de antorcha, contadores de rollo/escena/toma, interruptores MOS/Sync y código de tiempo SMPTE en vivo a 23.976/24/25/29.97/30/60 fps.
- FoV de Lentes y HUD de Profundidad de Campo: Comparador interactivo de encuadre en lienzo Canvas para Full-Frame, Super 35, ARRI Alexa 35, RED V-Raptor VV, MFT y sensores APS-C con cálculo hiperfocal y DoF cercano/lejano.
- Teleprónter de Guion Offline y Modo PiP: Desplazamiento fluido calibrado por WPM con inversión de espejo divisor de haz horizontal/vertical, tamaño de fuente ajustable, cuenta atrás y modo flotante PiP de Android.
- Panel de Ajustes Rápidos y Widget Glance: Inicia la pizarra digital instantáneamente desde Ajustes Rápidos o comprueba el estado activo desde tu pantalla de inicio.

CINE-SLATE PRO (Actualización Opcional):
- Desglose de Guion a Planos con Gemini 2.5 Flash: Analiza escenas de guion Fountain o texto plano en listas de planos estructuradas con estimaciones de lente, movimiento y tiempo de configuración (con alternativa determinista offline cuando no hay conexión).
- Sincronización en la Nube Multi-Rodaje: Google Sign-In opcional (Credential Manager + Firebase Identity Platform) y sincronización con Cloud Firestore en producciones, planos, tomas de pizarra, guiones y preajustes de cámara personalizados.
- Exportaciones para Clientes y DP: Hoja de llamada en PDF, hoja de contactos de storyboard, exportación de registro de tomas ALE/CSV y análisis de varianza de programación multidía.
- Sensores de Cámara Personalizados y Descompresión Anamórfica: Añade ventanas de sensores personalizadas y guías de descompresión anamórfica 1.33x / 1.8x / 2.0x.

Funciona 100% offline sin muro de registro obligatorio. Tus datos permanecen seguros en tu dispositivo.""",
        "changelog": "Versión inicial de CineSlate: lista de planos offline, pizarra digital, calculadora FoV, teleprónter y desglose opcional con IA Gemini y sincronización en la nube."
    },
    "pt-BR": {
        "title": "CineSlate: Lista e Claquete",
        "short_desc": "Lista de planos offline, claquete digital, calculadora de FoV e teleprompter.",
        "full_desc": """CineSlate é a suíte definitiva de produção cinematográfica 100% offline, projetada para equipes independentes, diretores, 1º ACs, diretores de fotografia e criadores independentes.

PRINCIPAIS RECURSOS:
- Prancheta de Campo Dividida: Organize cenas, tamanhos de planos, distâncias focais, movimentos de câmera e durações estimadas. Reordene planos, acompanhe o progresso e exporte listas limpas em CSV.
- Claquete Digital e SMPTE: Hastes articuladas animadas com estalo hápico, flash de sincronização óptica de 1 quadro, pulso de lanterna, contadores de Rolo/Cena/Take, alternadores MOS/Sync e código de tempo SMPTE ao vivo em 23.976/24/25/29.97/30/60 fps.
- FoV de Lentes e HUD de Profundidade de Campo: Comparador interativo de enquadramento em tela para sensores Full-Frame, Super 35, ARRI Alexa 35, RED V-Raptor VV, MFT e APS-C com cálculo hiperfocal e DoF próximo/distante.
- Teleprompter de Roteiro Offline e Modo PiP: Rolagem suave calibrada por WPM com espelhamento horizontal/vertical, tamanho de fonte ajustável, contagem regressiva e modo flutuante PiP do Android.
- Atalho de Configurações Rápidas e Widget Glance: Inicie a claquete digital instantaneamente pelas Configurações Rápidas ou verifique o status da claquete na tela inicial.

CINE-SLATE PRO (Atualização Opcional):
- Análise de Roteiro para Lista de Planos com Gemini 2.5 Flash: Analise cenas de roteiro Fountain ou texto simples em listas estruturadas com estimativas de lente, movimento e tempo de configuração (com fallback offline determinista).
- Sincronización em Nuvem Multi-Produção: Google Sign-In opcional (Credential Manager + Firebase Identity Platform) e sincronização via Cloud Firestore entre produções, planos, takes de claquete, roteiros e predefinições de câmera.
- Exportações para Clientes e DP: Folha de Chamada em PDF, folha de contatos de storyboard, exportação de log de takes ALE/CSV e análise de variação de cronograma.
- Sensores de Câmera Personalizados e Descompressão Anamórfica: Adicione janelas de sensores personalizadas e guias de descompressão anamórfica 1.33x / 1.8x / 2.0x.

Funciona 100% offline sem exigência de cadastro obrigatório. Seus dados permanecem seguros no seu dispositivo.""",
        "changelog": "Versão inicial do CineSlate: lista de planos offline, claquete digital, calculadora de FoV, teleprompter de roteiro e análise opcional com IA Gemini e nuvem."
    },
    "fr-FR": {
        "title": "CineSlate : Plans & Clap",
        "short_desc": "Liste de plans hors ligne, clap numérique, calculateur FoV et prompteur.",
        "full_desc": """CineSlate est la suite de production cinématographique 100 % hors ligne ultime, conçue pour les équipes indépendantes, réalisateurs, premiers assistants, chefs opérateurs et créateurs solo.

FONCTIONNALITÉS CLÉS :
- Presse-papiers de terrain divisé : Organisez les scènes, tailles de plans, focales, mouvements de caméra et durées estimées. Réorganisez les plans, suivez la progression et exportez des listes CSV propres.
- Clap numérique et SMPTE : Bras articulés animés avec retour haptique, flash de synchro optique 1 image, impulsion de torche, compteurs Bobine/Scène/Prise, bascules MOS/Sync et timecode SMPTE en direct à 23.976/24/25/29.97/30/60 ips.
- FoV d'objectifs et HUD de profondeur de champ : Comparateur de cadrage interactif sur canevas pour capteurs Full-Frame, Super 35, ARRI Alexa 35, RED V-Raptor VV, MFT et APS-C avec calcul hyperfocale et DoF proche/lointain.
- Prompteur de script hors ligne et mode PiP : Défilement fluide calibré par WPM avec inversion miroir horizontal/vertical, taille de police réglable, compte à rebours et mode flottant PiP Android.
- Tuile de paramètres rapides et widget Glance : Lancez le clap numérique instantanément depuis les paramètres rapides ou vérifiez le statut depuis l'écran d'accueil.

CINE-SLATE PRO (Mise à niveau optionnelle) :
- Découpage de script en plans par Gemini 2.5 Flash : Analysez des scènes de script Fountain ou texte brut en listes de plans structurées avec estimations d'objectifs, de mouvements et de temps de setup (avec repli déterministe hors ligne).
- Synchronisation cloud multi-tournage : Connexion Google facultative (Credential Manager + Firebase Identity Platform) et synchronisation Cloud Firestore entre tournages, plans, prises, scripts et préréglages de caméras personnalisés.
- Exports clients et chef op : Feuille de service PDF, feuille de contact storyboard, export de journal de prises ALE/CSV et analyse d'écart de planning.
- Capteurs de caméra personnalisés et désanamorphose : Ajoutez des fenêtres de capteurs personnalisées et des guides de désanamorphose 1.33x / 1.8x / 2.0x.

Fonctionne 100 % hors ligne sans mur d'inscription obligatoire. Vos données restent en toute sécurité sur votre appareil.""",
        "changelog": "Version initiale de CineSlate : liste de plans hors ligne, clap numérique, calculateur FoV, prompteur et découpage IA Gemini optionnel avec synchro cloud."
    },
    "de-DE": {
        "title": "CineSlate: Shot-Liste & Klappe",
        "short_desc": "Offline-Shot-Liste, digitale Klappe, Objektiv-FoV-Rechner und Teleprompter.",
        "full_desc": """CineSlate ist die ultimative 100% Offline-Filmproduktionssuite für Indie-Filmcrews, Regisseure, 1. Kameraassistenten, DoPs und Solo-Creator.

HAUPTMERKMALE:
- Geteilte Feld-Zwischenablage: Organisieren Sie Szenen, Einstellungsgrößen, Brennweiten, Kamerabewegungen und geschätzte Setup-Zeiten. Ordnen Sie Einstellungen neu an, verfolgen Sie den Fortschritt und exportieren Sie saubere CSV-Listen.
- Digitale Klappe & SMPTE-Slate: Animierte Klapparme mit haptischem Snap, 1-Frame-Optik-Sync-Blitz, Taschenlampen-Puls, Rolle/Szene/Take-Zählern, MOS/Sync-Umschaltern und Live-SMPTE-Timecode mit 23.976/24/25/29.97/30/60 fps.
- Objektiv-FoV & Schärfentiefe-HUD: Interaktiver Leinwand-Framing-Vergleich für Vollformat, Super 35, ARRI Alexa 35, RED V-Raptor VV, MFT- und APS-C-Sensoren mit Hyperfokal- und Nah/Fern-Berechnung.
- Offline-Skript-Teleprompter & PiP-Modus: WPM-kalibrierter, flüssiger Scroller mit horizontaler/vertikaler Spiegelung, einstellbarer Schriftgröße, Start-Countdown und schwebendem Android-PiP-Modus.
- Schnelleinstellungs-Kachel & Glance-Widget: Starten Sie die digitale Klappe sofort aus den Schnelleinstellungen oder prüfen Sie den Status vom Startbildschirm aus.

CINE-SLATE PRO (Optionales Upgrade):
- Gemini 2.5 Flash Skript-zu-Shot-Liste-Aufteilung: Analysieren Sie Fountain- oder Klartext-Drehbuchszenen in strukturierte Shot-Listen mit Objektiv-, Bewegungs- und Setup-Zeitschätzungen (mit deterministischem Offline-Fallback).
- Multi-Dreh Cloud-Sync: Optionaler Google-Login (Credential Manager + Firebase Identity Platform) und Cloud-Firestore-Synchronisierung über Produktionen, Einstellungen, Klappe-Takes, Skripte und benutzerdefinierte Kameravoreinstellungen.
- Kunden- & DoP-Exporte: PDF-Dispo, Storyboard-Kontaktbogen, ALE/CSV-Take-Log-Export und Terminvarianz-Analysen.
- Benutzerdefinierte Kamerasensoren & anamorphotische Entzerrung: Fügen Sie benutzerdefinierte Sensorfenster und 1.33x / 1.8x / 2.0x anamorphotische Entzerrungshilfen hinzu.

Funktioniert zu 100 % offline ohne obligatorischen Registrierungszwang. Ihre Daten bleiben sicher auf Ihrem Gerät.""",
        "changelog": "Erstveröffentlichung von CineSlate: Offline-Shot-Liste, digitale Klappe, Objektiv-FoV-Rechner, Skript-Teleprompter sowie optionale Gemini-KI-Aufteilung und Cloud-Sync."
    },
    "it-IT": {
        "title": "CineSlate: Inquadrature & Ciak",
        "short_desc": "Lista inquadrature offline, ciak digitale, calcolatore FoV e gobbo.",
        "full_desc": """CineSlate è la suite di produzione cinematografica definitiva al 100% offline, pensata per troupe indipendenti, registi, assistenti operatori, direttori della fotografia e creator singoli.

CARATTERISTICHE PRINCIPALI:
- Appunti di campo suddivisi: Organizza scene, dimensioni inquadratura, focali, movimenti di camera e durate stimate. Riordina le inquadrature, monitora i progressi ed esporta elenchi CSV puliti.
- Ciak Digitale e SMPTE Slate: Bacchette incernierate animate con scatto aptico, flash di sincronizzazione ottica a 1 fotogramma, impulso torcia, contatori Rullo/Scena/Take, interruttori MOS/Sync e timecode SMPTE live a 23.976/24/25/29.97/30/60 fps.
- FoV delle Lenti e HUD di Profondità di Campo: Comparatore di inquadratura interattivo per sensori Full-Frame, Super 35, ARRI Alexa 35, RED V-Raptor VV, MFT e APS-C con calcolo iperfocale e DoF vicino/lontano.
- Teleprompter di Sceneggiatura Offline e Modalità PiP: Scroller fluido calcolato in WPM con inversione a specchio orizzontale/verticale, dimensione carattere regolabile, conto alla rovescia e modalità mobile PiP di Android.
- Riquadro Impostazioni Rapide e Widget Glance: Avvia il ciak digitale istantaneamente dalle impostazioni rapide o controlla lo stato dalla schermata iniziale.

CINE-SLATE PRO (Aggiornamento Opzionale):
- Analisi di Sceneggiatura in Inquadrature con Gemini 2.5 Flash: Analizza scene di sceneggiatura Fountain o testo semplice in elenchi strutturati con stime di lente, movimento e tempo di setup (con fallback offline deterministico).
- Sincronizzazione Cloud Multi-Ripresa: Accesso Google facoltativo (Credential Manager + Firebase Identity Platform) e sincronizzazione Cloud Firestore tra produzioni, inquadrature, take del ciak, sceneggiature e preset di camera personalizzati.
- Esportazioni per Clienti e DP: Ordine del giorno PDF, foglio contatti storyboard, esportazione log take ALE/CSV e analisi della varianza della programmazione.
- Sensori di Camera Personalizzati e Desqueeze Anamorfico: Aggiungi finestre sensore personalizzate e guide di desqueeze anamorfico 1.33x / 1.8x / 2.0x.

Funziona al 100% offline senza obbligo di registrazione. I tuoi dati rimangono al sicuro sul tuo dispositivo.""",
        "changelog": "Versione iniziale di CineSlate: lista inquadrature offline, ciak digitale, calcolatore FoV, teleprompter e analisi opzionale con IA Gemini e sync cloud."
    },
    "ja-JP": {
        "title": "CineSlate: ショットリスト & スレート",
        "short_desc": "オフラインショットリスト、デジタルカチンコ、レンズFoV計算機、プロンプター。",
        "full_desc": """CineSlateは、インディーズ映画クルー、監督、1st AC、DP、個人クリエイター向けに構築された100%オフラインの究極の映像制作スイートです。

主な機能：
- 分割フィールドクリップボード：シーン、ショットサイズ、焦点距離、カメラワーク、推定セットアップ時間を整理。ショットの並べ替え、進捗管理、クリーンなCSVリストのエクスポートが可能。
- デジタルカチンコ＆SMPTEスレート：ハプティックスナップ付きアニメーションスティック、1フレーム光学的同期フラッシュ、トーチパルス、ロール/シーン/テイクカウンター、MOS/Syncトグル、23.976/24/25/29.97/30/60 fpsのライブSMPTEタイムコード。
- レンズFoV＆被写界深度HUD：フルフレーム、Super 35、ARRI Alexa 35、RED V-Raptor VV、MFT、APS-Cセンサーに対応した過焦点距離および近景/遠景計算機能付きのインタラクティブなキャンバスフレーミング比較ツール。
- オフライン台本プロンプター＆PiPモード：WPM校正済みスムーズスクローラー（水平/垂直ミラー反転、フォントサイズ調整、カウントダウン、Android PiPフローティングモード付き）。
- クイック設定タイル＆Glanceウィジェット：クイック設定からデジタルカチンコを即座に起動するか、ホーム画面からアクティブスレートの状態を確認。

CINE-SLATE PRO（オプションアップグレード）：
- Gemini 2.5 Flashによる台本・ショットリストブレイクダウン：Fountainまたはプレーンテキストの脚本シーンを、レンズ、動き、セットアップ時間の見積もり付きの構造化ショットリストに自動解析（切断時は決定論的オフラインフォールバック）。
- マルチ撮影クラウド同期：オプションのGoogleサインイン（Credential Manager + Firebase Identity Platform）と、プロダクション、ショット、スレートテイク、台本、カスタムカメラプリセット間のCloud Firestore同期。
- クライアント/DP向けエクスポート：PDFコールシート、ストーリーボードコンタクトシート、ALE/CSVテイクログエクスポート、複数日スケジュール差異分析。
- カスタムカメラセンサー＆アナモルフィックデスクイーズ：カスタムセンサーゲートと1.33x / 1.8x / 2.0xアナモルフィックデスクイーズガイドを追加。

必須のサインアップウォールなしで100%オフラインで動作します。データはデバイス内に安全に保管されます。""",
        "changelog": "CineSlateの初期リリース：オフラインショットリスト、デジタルカチンコ、レンズFoV計算機、台本プロンプター、オプションのGemini AIブレイクダウンとクラウド同期。"
    },
    "ko-KR": {
        "title": "CineSlate: 샷 리스트 & 슬레이트",
        "short_desc": "오프라인 샷 리스트, 디지털 슬레이트, 렌즈 FoV 계산기 및 프롬프터.",
        "full_desc": """CineSlate는 독립 영화 크루, 감독, 퍼스트 AC, 촬영감독(DP), 1인 크리에이터를 위해 제작된 100% 오프라인 최고의 영상 제작 스위트입니다.

주요 기능:
- 분할 필드 클립보드: 신(Scene), 샷 사이즈, 초점 거리, 카메라 무브먼트, 예상 셋업 시간을 정리하세요. 샷 재정렬, 진행 상황 추적 및 깔끔한 CSV 샷 리스트 내보내기.
- 디지털 슬레이트 & SMPTE 클라퍼: 햅틱 스냅 애니메이션 스틱, 1프레임 광학 동기화 플래시, 토치 펄스, 롤/신/테이크 카운터, MOS/Sync 토글 및 23.976/24/25/29.97/30/60 fps 라이브 SMPTE 타임코드.
- 렌즈 FoV & 심도 HUD: 풀프레임, 슈퍼 35, ARRI Alexa 35, RED V-Raptor VV, MFT, APS-C 센서 지원 및 과초점 거리와 근/원거리 DoF 계산 기능이 포함된 인터랙티브 캔버스 프레이밍 비교기.
- 오프라인 시나리오 프롬프터 & PiP 모드: WPM 보정 스무스 스크롤러, 수평/수직 미러 반전, 글꼴 크기 조절, 카운트다운 및 Android PiP 플로팅 모드.
- 빠른 설정 타일 & Glance 위젯: 빠른 설정에서 디지털 슬레이트를 즉시 실행하거나 홈 화면에서 활성 슬레이트 상태를 확인하세요.

CINE-SLATE PRO (선택적 업그레이드):
- Gemini 2.5 Flash 시나리오 브레이크다운: Fountain 또는 일반 텍스트 시나리오 신을 렌즈, 무브먼트, 셋업 시간 추정치가 포함된 구조화된 샷 리스트로 분석 (연결 끊김 시 결정론적 오프라인 폴백).
- 멀티 촬영 클라우드 동기화: 선택적 Google 로그인 (Credential Manager + Firebase Identity Platform) 및 프로덕션, 샷, 슬레이트 테이크, 시나리오, 커스텀 카메라 프리셋 간의 Cloud Firestore 동기화.
- 클라이언트/DP 내보내기: PDF 콜시트, 스토리보드 콘택트 시트, ALE/CSV 테이크 로그 내보내기 및 멀티데이 스케줄 편차 분석.
- 커스텀 카메라 센서 & 아나모픽 디스퀴즈: 커스텀 센서 게이트 및 1.33x / 1.8x / 2.0x 아나모픽 디스퀴즈 가이드 추가.

필수 가입 벽 없이 100% 오프라인으로 작동합니다. 데이터는 기기 내에 안전하게 유지됩니다.""",
        "changelog": "CineSlate 초기 릴리스: 오프라인 샷 리스트, 디지털 슬레이트, 렌즈 FoV 계산기, 시나리오 프롬프터, 선택적 Gemini AI 브레이크다운 및 클라우드 동기화."
    },
    "zh-CN": {
        "title": "CineSlate: 分镜头表与场记板",
        "short_desc": "离线分镜头表、数字场记板、镜头视场角计算器与提词器。",
        "full_desc": """CineSlate 是专为独立电影剧组、导演、大助（1st AC）、摄影指导（DP）及独立创作者打造的 100% 离线专业影视制作套件。

核心功能：
- 动态分栏剪贴板：井井有条地管理场次、景别、焦距、运镜方式与预估布光时间。支持镜头重排、进度追踪及一键导出干净的 CSV 分镜头表。
- 数字场记板与 SMPTE 时间码：带触觉震动反馈的动态打板杆、1帧光学同步闪光灯、补光灯脉冲、卷号/场/条计数器、MOS/同期声切换，以及支持 23.976/24/25/29.97/30/60 fps 的实时 SMPTE 时间码。
- 镜头视场角与景深 HUD：全画幅、Super 35、ARRI Alexa 35、RED V-Raptor VV、MFT 及 APS-C 传感器交互式取景比较器，支持超焦距与近/远景深计算。
- 离线剧本提词器与画中画模式：WPM 校准平滑滚动器，支持水平/垂直镜像翻转、字号调节、倒计时及 Android 画中画悬浮窗模式。
- 快捷设置磁贴与 Glance 小组件：从快捷设置面板秒开数字场记板，或在主屏幕实时查看场记状态。

CINE-SLATE PRO（可选升级）：
- Gemini 2.5 Flash 智能剧本拆解：自动将 Fountain 格式或纯文本剧本场景解析为包含镜头、运镜和布光时间估算的结构化分镜头表（离线时自动切换至确定性本地解析器）。
- 多拍摄项目云端同步：可选 Google 登录（Credential Manager + Firebase 身份平台）并通过 Cloud Firestore 同步拍摄项目、分镜头、场记条、剧本与自定义相机预设。
- 客户与摄影指导导出功能：PDF 通告单、分镜头故事板联系单、ALE/CSV 条日志导出及多日拍摄进度偏差分析。
- 自定义相机传感器与变形宽银幕反挤压：添加自定义传感器闸门及 1.33x / 1.8x / 2.0x 变形宽银幕辅助框。

100% 离线运行，无强制注册墙。您的所有数据均安全保存在您的设备本地。""",
        "changelog": "CineSlate 初始版本：离线分镜头表、数字场记板、镜头 FoV 计算器、剧本提词器，以及可选的 Gemini AI 智能拆解与云端同步功能。"
    },
    "hi-IN": {
        "title": "CineSlate: शॉट लिस्ट और स्लेट",
        "short_desc": "ऑफ़लाइन शॉट लिस्ट, डिजिटल क्लैपरबोर्ड, लेंस FoV कैलकुलेटर और टेलीप्रोम्प्टर।",
        "full_desc": """CineSlate स्वतंत्र फिल्म क्रू, निर्देशक, 1st ACs, DPs और एकल क्रिएटर्स के लिए बनाई गई 100% ऑफ़लाइन परम सिनेमैटोग्राफी प्रोडक्शन सूट है।

प्रमुख विशेषताऐं:
- विभाजित क्षेत्र क्लिपबोर्ड: दृश्यों, शॉट आकारों, फोकल लंबाई, कैमरा मूवमेंट और अनुमानित सेटअप अवधि को व्यवस्थित करें। शॉट्स को पुनर्व्यवस्थित करें, प्रगति ट्रैक करें और स्वच्छ CSV शॉट लिस्ट निर्यात करें।
- डिजिटल क्लैपरबोर्ड और SMPTE स्लेट: हैप्टिक स्नैप के साथ एनिमेटेड हिंज्ड स्टिक्स, 1-फ़्रेम ऑप्टिकल सिंक फ्लैश, टॉर्च पल्स, रोल/सीन/टेक काउंटर, MOS/Sync टॉगल और लाइव 23.976/24/25/29.97/30/60 fps SMPTE टाइमकोड।
- लेंस FoV और डेप्थ-ऑफ़-फील्ड HUD: फुल-फ्रेम, सुपर 35, ARRI Alexa 35, RED V-Raptor VV, MFT, और APS-C सेंसर पर हाइपरफोकल और पास/दूर DoF गणना के साथ इंटरैक्टिव कैनवास फ़्रेमिंग तुलادित्र।
- ऑफ़लाइन स्क्रिप्ट टेलीप्रोम्प्टर और PiP मोड: क्षैतिज/ऊर्ध्वाधर बीम-splitter मिरर फ्लिप, समायोज्य फ़ॉन्ट आकार, लीड-इन काउंटडाउन और Android PiP फ़्लोटिंग HUD मोड के साथ WPM-कैलिब्रेटेड सुचारू स्क्रोलर।
- क्विक सेटिंग्स टाइल और Glance विजेट: क्विक सेटिंग्स से तुरंत डिजिटल क्लैपरबोर्ड लॉन्च करें या अपनी होम स्क्रीन से सक्रिय स्लेट स्थिति की जाँच करें।

CINE-SLATE PRO (वैकल्पिक अपग्रेड):
- Gemini 2.5 Flash स्क्रिप्ट-टू-शॉटलिस्ट ब्रेकडाउन: Fountain या सादे पाठ की पटकथा दृश्यों को लेंस, मूवमेंट और सेटअप समय अनुमानों के साथ संरचित शॉट सूचियों में पार्स करें (डिस्कनेक्ट होने पर deterministic ऑफ़लाइन फ़ॉलबैक के साथ)।
- मल्टी-शूट क्लाउड सिंक: वैकल्पिक Google साइन-इन (Credential Manager + Firebase Identity Platform) और प्रोडक्शंस, शॉट्स, स्लेट टेक्स, स्क्रिप्ट्स और कस्टम कैमरा प्रीसेट के बीच Cloud Firestore सिंक।
- क्लाइंट/DP निर्यात: PDF कॉल-शीट और स्टोरीबोर्ड संपर्क-शीट और ALE/CSV टेक-लॉग निर्यात और बहु-दिवसीय शेड्यूल भिन्नता विश्लेषण।
- कस्टम कैमरा सेंसर और एनामोर्फ़िक डिस्क्वीज़: कस्टम सेंसर गेट और 1.33x / 1.8x / 2.0x एनामोर्फ़िक डिस्क्वीज़ गाइड जोड़ें।

बिना किसी अनिवार्य साइन-अप वॉल के 100% ऑफ़लाइन काम करता है। आपका डेटा आपके डिवाइस पर सुरक्षित रहता है।""",
        "changelog": "CineSlate का प्रारंभिक रिलीज़: ऑफ़लाइन शॉट लिस्ट, डिजिटल क्लैपरबोर्ड, लेंस FoV कैलकुलेटर, स्क्रिप्ट टेलीप्रोम्प्टर, और वैकल्पिक Gemini AI ब्रेकडाउन और क्लाउड सिंक।"
    },
    "id": {
        "title": "CineSlate: Daftar Shot & Clapper",
        "short_desc": "Daftar shot offline, clapperboard digital, kalkulator FoV lensa & teleprompter.",
        "full_desc": """CineSlate adalah suite produksi sinematografi 100% offline terbaik yang dibangun untuk kru film independen, sutradara, 1st AC, DP, dan kreator solo.

FITUR UTAMA:
- Papan Klip Bidang Terbagi: Atur adegan, ukuran shot, focal length, gerakan kamera, dan perkiraan durasi setup. Susun ulang shot, lacak progres, dan ekspor daftar shot CSV yang rapi.
- Clapperboard Digital & SMPTE Slate: Batang engsel animasi dengan snap haptik, flash sinkronisasi optik 1-frame, pulsa senter, penghitung Roll/Scene/Take, tombol MOS/Sync, dan timecode SMPTE langsung pada 23.976/24/25/29.97/30/60 fps.
- FoV Lensa & HUD Kedalaman Lapangan: Pembanding framing kanvas interaktif di seluruh sensor Full-Frame, Super 35, ARRI Alexa 35, RED V-Raptor VV, MFT, dan APS-C dengan perhitungan hiperfokal dan DoF dekat/jauh.
- Teleprompter Skrip Offline & Mode PiP: Scroller halus terkalibrasi WPM dengan flip cermin horizontal/vertikal, ukuran font yang dapat disesuaikan, hitung mundur, dan mode mengambang PiP Android.
- Ubin Pengaturan Cepat & Widget Glance: Luncurkan clapperboard digital secara instan dari Pengaturan Cepat atau periksa status slate aktif dari layar beranda Anda.

CINE-SLATE PRO (Pembaruan Opsional):
- Analisis Skrip ke Daftar Shot Gemini 2.5 Flash: Parsing adegan skrip Fountain atau teks biasa ke dalam daftar shot terstruktur dengan perkiraan lensa, gerakan, dan waktu setup (dengan fallback offline deterministik saat terputus).
- Sinkronisasi Cloud Multi-Syuting: Google Sign-In opsional (Credential Manager + Firebase Identity Platform) dan sinkronisasi Cloud Firestore di seluruh produksi, shot, take slate, skrip, dan preset kamera kustom.
- Ekspor Klien/DP: Call Sheet PDF & Contact Sheet Storyboard ditambah ekspor log take ALE/CSV dan analisis varians jadwal multi-hari.
- Sensor Kamera Kustom & Desqueeze Anamorfik: Tambahkan jendela sensor kustom dan panduan desqueeze anamorfik 1.33x / 1.8x / 2.0x.

Beroperasi 100% offline tanpa dinding pendaftaran wajib. Data Anda tetap aman di perangkat Anda.""",
        "changelog": "Rilis perdana CineSlate: daftar shot offline, clapperboard digital, kalkulator FoV lensa, teleprompter skrip, dan analisis AI Gemini opsional serta sinkronisasi cloud."
    },
    "tr-TR": {
        "title": "CineSlate: Plan Listesi & Klapa",
        "short_desc": "Çevrimdışı plan listesi, dijital klapa, lens FoV hesaplayıcı ve prompter.",
        "full_desc": """CineSlate, bağımsız film ekipleri, yönetmenler, 1. kamera asistanları, Görüntü Yönetmenleri (DP) ve solo içerik üreticileri için tasarlanmış %100 çevrimdışı nihai sinematografi prodüksiyon paketidir.

TEMEL ÖZELLİKLER:
- Bölünmüş Saha Panosu: Sahneleri, plan boyutlarını, odak uzaklıklarını, kamera hareketlerini ve tahmini kurulum sürelerini organize edin. Planları yeniden sıralayın, ilerlemeyi takip edin ve temiz CSV plan listeleri dışa aktarın.
- Dijital Klapa ve SMPTE Slate: Haptik snap özellikli hareketli klapa kolları, 1 kare optik senkronizasyon flaşı, lamba darbesi, Roll/Sahne/Tekrar sayaçları, MOS/Sync anahtarları ve saniyede 23.976/24/25/29.97/30/60 kare canlı SMPTE zaman kodu.
- Lens FoV ve Alan Derinliği HUD: Tam Kare, Super 35, ARRI Alexa 35, RED V-Raptor VV, MFT ve APS-C sensörlerinde hiperfokal ve yakın/uzak DoF hesaplamalı interaktif tuval çerçeveleme karşılaştırıcı.
- Çevrimdışı Senaryo Teleprompter & PiP Modu: Yatay/dikey ayna çevirme, ayarlanabilir yazı tipi boyutu, başlangıç geri sayımı ve Android PiP yüzen moduna sahip WPM kalibrasyonlu pürüzsüz kaydırıcı.
- Hızlı Ayarlar Kutucuğu ve Glance Widget: Dijital klapayı Hızlı Ayarlar'dan anında başlatın veya ana ekranınızdan aktif klapa durumunu kontrol edin.

CINE-SLATE PRO (İsteğe Bağlı Yükseltme):
- Gemini 2.5 Flash Senaryo-Plan Listesi Dağılımı: Fountain veya düz metin senaryo sahnelerini lens, hareket ve kurulum süresi tahminleriyle yapılandırılmış plan listelerine ayrıştırın (bağlantı yokken deterministik çevrimdışı yedekle).
- Çoklu Çekim Bulut Senkronizasyonu: İsteğe bağlı Google ile Giriş Yap (Credential Manager + Firebase Identity Platform) ve prodüksiyonlar, planlar, klapa alımları, senaryolar ve özel kamera ön ayarları arasında Cloud Firestore senkronizasyonu.
- Müşteri ve DP Dışa Aktarımları: PDF Çağrı Listesi ve Storyboard İletişim Sayfası artı ALE/CSV alım günlüğü dışa aktarımı ve çok günlük program sapma analizleri.
- Özel Kamera Sensörleri ve Anamorfik Sıkıştırma Giderme: Özel sensör pencereleri ve 1.33x / 1.8x / 2.0x anamorfik sıkıştırma giderme kılavuzları ekleyin.

Zorunlu kayıt duvarı olmaksızın %100 çevrimdışı çalışır. Verileriniz cihazınızda güvenle kalır.""",
        "changelog": "CineSlate'in ilk sürümü: çevrimdışı plan listesi, dijital klapa, lens FoV hesaplayıcı, senaryo prompteri ve isteğe bağlı Gemini AI dağılımı ile bulut senkronizasyonu."
    },
    "ar": {
        "title": "CineSlate: قائمة اللقطات والكلاكيت",
        "short_desc": "قائمة لقطات بدون إنترنت، كلاكيت رقمي، حاسبة زاوية العدسة وملقن.",
        "full_desc": """CineSlate هو التطبيق الإنمائي السينمائي النهائي الذي يعمل بدون إنترنت بنسبة 100%، والمصمم خصيصًا لطواقم الأفلام المستقلة والمخرجين والمساعدين الأولين ومديري التصوير والمصممين المنفردين.

الميزات الرئيسية:
- حافظة الحقل المقسمة: تنظيم المشاهد وأحجام اللقطات والأطوال البؤرية وحركات الكاميرا والمدد الزمنية المقدرة للإعداد. إعادة ترتيب اللقطات، تتبع التقدم، وتصدير قوائم لقطات CSV منظمة.
- لوحة الكلاكيت الرقمية وSMPTE: أعمدة مفصلية متحركة مع رد فعل لمسي، فلاش مزامنة بصري بإطار واحد، نبضة مصباح، عدادات اللفة/المشهد/التخذ، تبديلات MOS/Sync، وشفرة وقت SMPTE الحية بمعدل 23.976/24/25/29.97/30/60 إطارًا في الثانية.
- زاوية العدسة وعرض عمق المجال HUD: مقارن إطار تفعيلي عبر مستشعرات Full-Frame وSuper 35 وARRI Alexa 35 وRED V-Raptor VV وMFT وAPS-C مع حساب المسافة البؤرية الفائقة وعمق المجال القريب/البعيد.
- ملقن النص بدون إنترنت وضع PiP: شاشة تمرير سلسة بمعايرة WPM مع انعكاس مرآة أفقي/عمودي، حجم خط قابل للتعديل، العد التنازلي، ووضع PiP العائم لنظام Android.
- بلاطة الإعدادات السريعة وودجت Glance: تشغيل الكلاكيت الرقمي فورًا من الإعدادات السريعة أو التحقق من حالة الكلاكيت النشط من الشاشة الرئيسية.

CINE-SLATE PRO (ترقية اختيارية):
- تحليل السيناريو إلى لقطات بواسطة Gemini 2.5 Flash: تحليل مشاهد سيناريو Fountain أو النص العادي إلى قوائم لقطات مهيكلة مع تقديرات العدسة والحركة ووقت الإعداد (مع بديل محلي عند انقطاع الاتصال).
- مزامنة السحابة لتصويرات متعددة: تسجيل دخول اختياري بـ Google (Credential Manager + Firebase Identity Platform) ومزامنة Cloud Firestore عبر الإنتاج واللقطات وتخذات الكلاكيت والسيناريوهات وإعدادات الكاميرا المخصصة.
- تصديرات العملاء ومديري التصوير: ورقة اتصال PDF، ورقة جهات اتصال لوحة القصة، تصدير سجل تخذات ALE/CSV، وتحليلات تباين جدول الإنتاج المتعدد الأيام.
- مستشعرات كاميرا مخصصة وإلغاء الضغط الأنامورفي: إضافة بوابات مستشعر مخصصة وأدلة إلغاء الضغط الأنامورفي 1.33x / 1.8x / 2.0x.

يعمل بدون إنترنت بنسبة 100% بدون جدار تسجيل اجباري. تبقى بياناتك آمنة على جهازك.""",
        "changelog": "الإصدار الأول من CineSlate: قائمة لقطات بدون إنترنت، كلاكيت رقمي، حاسبة زاوية العدسة، ملقن نصوص، وتحليل ذكاء اصطناعي اختيارى ومزامنة سحابية."
    }
}

for locale, data in METADATA.items():
    loc_dir = fastlane_dir / locale
    loc_dir.mkdir(parents=True, exist_ok=True)
    changelog_dir = loc_dir / "changelogs"
    changelog_dir.mkdir(parents=True, exist_ok=True)
    
    (loc_dir / "title.txt").write_text(data["title"], encoding="utf-8")
    (loc_dir / "short_description.txt").write_text(data["short_desc"], encoding="utf-8")
    (loc_dir / "full_description.txt").write_text(data["full_desc"], encoding="utf-8")
    (changelog_dir / "10000.txt").write_text(data["changelog"], encoding="utf-8")
    print(f"Written Fastlane metadata for {locale}")

print("All Fastlane metadata files generated successfully!")
