# Generates design/mockups/real-ui.html — an exact static replica of the
# Daygrid app UI (Material 3 dark theme) for import into Figma via html.to.design.
# Values are taken from Theme.kt, Palettes.kt, HabitListScreen.kt,
# HabitDetailScreen.kt, HabitEditScreen.kt, Dialogs.kt, HabitConfigureActivity.kt,
# GridBitmapRenderer.kt, widget_layout.xml.
import datetime as dt
import html

TODAY = dt.date(2026, 12, 6)  # Sunday; ru locale week starts Monday
WEEKS = 53

# M3 dark scheme (Theme.kt + material3 baseline defaults)
BG = "#101410"
ON_SURFACE = "#E6E0E9"
ON_SURFACE_VARIANT = "#C1C9BD"
OUTLINE = "#938F99"
PRIMARY = "#39D353"
ON_PRIMARY = "#00390E"
PRIMARY_CONTAINER = "#196C2E"
ON_PRIMARY_CONTAINER = "#A5F0B8"
SECONDARY = "#B8CCB4"
ERROR = "#F2B8B5"
SURFACE_CONTAINER_LOW = "#1D1B20"   # Card container
SURFACE_CONTAINER = "#211926"       # Menu
SURFACE_CONTAINER_HIGH = "#2B2930"  # Dialog

# Green palette dark (Palettes.kt)
P_EMPTY, P_L1, P_L2, P_L3, P_L4 = "#161B22", "#033A16", "#196C2E", "#2EA043", "#39D353"
ALL_PALETTES_DARK = {
    "green":  ["#161B22", "#033A16", "#196C2E", "#2EA043", "#39D353"],
    "blue":   ["#161B22", "#0B2D52", "#14508F", "#2180D8", "#58B6FF"],
    "orange": ["#161B22", "#4D2804", "#8F4A08", "#D97708", "#FFAB4D"],
    "purple": ["#161B22", "#2A1654", "#4B2A91", "#7442E0", "#A97DFF"],
    "pink":   ["#161B22", "#521531", "#8F2156", "#D43D7D", "#FF7FB3"],
}

MONTHS_RU = ["янв", "фев", "мар", "апр", "мая", "июн", "июл", "авг", "сен", "окт", "ноя", "дек"]

CSS = """
*{box-sizing:border-box;margin:0;padding:0}
body{background:#0b0e11;color:ON_SURFACE;font-family:Roboto,'Segoe UI',sans-serif;
     padding:30px;display:flex;flex-direction:column;align-items:center;gap:14px}
h1{font-size:22px;font-weight:700}
.sub{color:#8B949E;font-size:13px;margin-top:-8px;text-align:center;line-height:1.5}
.screenlabel{width:412px;margin:34px 0 10px;font-size:15px;font-weight:700;color:PRIMARY}
.screenlabel span{display:block;font-size:12px;font-weight:400;color:#8B949E;margin-top:3px;line-height:1.45}
.row{display:flex;gap:34px;align-items:flex-start;flex-wrap:wrap;justify-content:center}
.phone{width:412px;height:892px;background:BG;border:1px solid #2A3038;border-radius:26px;
       overflow:hidden;position:relative;box-shadow:0 18px 50px rgba(0,0,0,.5)}
.topbar{height:64px;display:flex;align-items:center;padding:0 4px;gap:2px}
.topbar .title{font-size:24px;color:ON_SURFACE;padding-left:12px;flex:1}
.iconbtn{width:48px;height:48px;display:flex;align-items:center;justify-content:center;
         color:ON_SURFACE_VARIANT;flex:none}
.iconbtn.primary{color:PRIMARY}
.card{background:SURFACE_CONTAINER_LOW;border-radius:12px}
.fab{position:absolute;right:16px;bottom:16px;width:56px;height:56px;border-radius:16px;
     background:PRIMARY_CONTAINER;display:flex;align-items:center;justify-content:center;
     color:ON_PRIMARY_CONTAINER}
.minititle{font-size:16px;font-weight:500;color:ON_SURFACE}
.bodymed{font-size:14px;color:ON_SURFACE_VARIANT}
.bodysm{font-size:12px}
.lc{padding:16px;display:flex;flex-direction:column;gap:12px}
.center{display:flex;align-items:center;justify-content:center}
/* dialog */
.dim{position:absolute;inset:0;background:rgba(0,0,0,.5);display:flex;
     align-items:center;justify-content:center;padding:24px}
.dialog{background:SURFACE_CONTAINER_HIGH;border-radius:28px;padding:24px;width:100%}
.dialog .dtitle{font-size:24px;color:ON_SURFACE;margin-bottom:16px;line-height:1.33}
.dialog .dtext{font-size:14px;color:ON_SURFACE;line-height:1.5}
.drow{display:flex;justify-content:flex-end;gap:8px;margin-top:24px}
.tbtn{font-size:14px;font-weight:500;color:PRIMARY;padding:10px 12px;border-radius:20px}
.tbtn.err{color:ERROR}
/* outlined text field */
.otf{height:56px;border:1px solid OUTLINE;border-radius:4px;position:relative;margin-top:0px}
.otf .flabel{position:absolute;top:-8px;left:12px;background:SURFACE_CONTAINER_HIGH;
             padding:0 4px;font-size:12px;color:ON_SURFACE_VARIANT}
.otf .flabel2{position:absolute;top:-8px;left:12px;background:BG;padding:0 4px;
              font-size:12px;color:ON_SURFACE_VARIANT}
.otf .val{position:absolute;top:16px;left:16px;font-size:16px;color:ON_SURFACE}
.otf .cursor{position:absolute;top:16px;left:17px;width:2px;height:24px;background:PRIMARY}
/* form */
.formlabel{font-size:14px;font-weight:500;color:ON_SURFACE}
.radio{width:20px;height:20px;border-radius:50%;border:2px solid ON_SURFACE_VARIANT;flex:none}
.radio.on{border-color:PRIMARY;position:relative}
.radio.on::after{content:'';position:absolute;inset:3px;border-radius:50%;background:PRIMARY}
.palsw{display:flex;gap:3px;padding:8px;border-radius:12px}
.palsw.on{background:PRIMARY_CONTAINER}
.pd{width:14px;height:14px;border-radius:50%}
.btn{height:40px;border-radius:20px;background:PRIMARY;color:ON_PRIMARY;font-size:14px;
     font-weight:500;display:flex;align-items:center;justify-content:center}
/* menu */
.menu{background:SURFACE_CONTAINER;border-radius:4px;box-shadow:0 8px 24px rgba(0,0,0,.5);
      padding:8px 0;position:absolute;top:196px;right:20px;width:212px;z-index:5}
.menu .mi{display:flex;align-items:center;gap:12px;padding:12px 16px;font-size:14px;color:ON_SURFACE}
/* widget */
.wallpaper{position:absolute;inset:0;padding:28px 16px;
  background:radial-gradient(120px 160px at 82% 12%, #4b3a6b 0%, transparent 70%),
             radial-gradient(150px 200px at 12% 85%, #274a6d 0%, transparent 70%),
             linear-gradient(160deg,#241f31 0%, #1a2130 60%, #131a24 100%)}
.widget{background:rgba(22,27,34,.75);border-radius:18px;padding:4px;margin-bottom:16px;
        box-shadow:0 10px 30px rgba(0,0,0,.35)}
.wname{font-size:12px;font-weight:700;color:#E6EDF3;padding:2px 4px 2px}
.wmsg{font-size:12px;color:#8B949E;display:flex;align-items:center;justify-content:center;
      height:130px;padding:0 16px;text-align:center}
.hint{font-size:11px;color:#8B949E;margin:0 0 6px 6px}
"""


def icon(name, color, size=24):
    paths = {
        "check": "M9 16.17 4.83 12l-1.43 1.43L9 19 21 7l-1.41-1.41z",
        "add": "M19 13h-6v6h-2v-6H5v-2h6V5h2v6h6z",
        "more": "M12 8c1.1 0 2-.9 2-2s-.9-2-2-2-2 .9-2 2 .9 2 2 2zm0 2c-1.1 0-2 .9-2 2s.9 2 2 2 2-.9 2-2-.9-2-2-2zm0 6c-1.1 0-2 .9-2 2s.9 2 2 2 2-.9 2-2-.9-2-2-2z",
        "back": "M20 11H7.83l5.59-5.59L12 4l-8 8 8 8 1.41-1.41L7.83 13H20z",
        "edit": "M3 17.25V21h3.75L17.81 9.94l-3.75-3.75L3 17.25zM20.71 7.04c.39-.39.39-1.02 0-1.41l-2.34-2.34c-.39-.39-1.02-.39-1.41 0l-1.83 1.83 3.75 3.75 1.83-1.83z",
    }
    return (f'<svg width="{size}" height="{size}" viewBox="0 0 24 24" fill="{color}">'
            f'<path d="{paths[name]}"/></svg>')


# ---------- grid engine (mirrors MonthSections.kt / HabitDetailScreen YearGrid) ----------

def build_dates(weeks=WEEKS):
    start = TODAY - dt.timedelta(days=(TODAY.weekday()) + (weeks - 1) * 7)
    return [start + dt.timedelta(days=i) for i in range(weeks * 7)]


def month_sections(dates):
    order, by_month = [], {}
    for i, d in enumerate(dates):
        m = (d.year, d.month)
        if m not in by_month:
            by_month[m] = []
            order.append(m)
        w = i // 7
        if not by_month[m] or by_month[m][-1] != w:
            by_month[m].append(w)
    return [(m, by_month[m]) for m in order]


def width_units(sections, gap=1.5):
    return sum(len(w) for _, w in sections) + (len(sections) - 1) * gap


def section_starts(sections, gap=1.5):
    starts, u = {}, 0.0
    for i, (m, _) in enumerate(sections):
        starts[m] = u
        u += len(sections[i][1]) + gap
    return starts


def year_grid_html(marked_days_ago, past_levels=None):
    """App YearGrid: CELL_SIZE=12dp, square 0.9, corner 0.18, no gaps inside week,
    1.5-unit gap between month sections, today ring onSurfaceVariant."""
    dates = build_dates()
    sections = month_sections(dates)
    starts = section_starts(sections)
    pitch, side = 12, 10.8
    off = side / 2 - pitch / 2
    divs = []
    today_idx = WEEKS * 7 - 1 - TODAY.weekday()  # index of today in column-major
    for i, d in enumerate(dates):
        m = (d.year, d.month)
        if m not in starts:
            continue
        sec_i = [j for j, s in enumerate(sections) if s[0] == m][0]
        local = sections[sec_i][1].index(i // 7)
        x = (starts[m] + local) * pitch
        y = (i % 7) * pitch
        days_ago = (TODAY - d).days
        if days_ago < 0:
            color, alpha = P_EMPTY, 0.45
        elif days_ago in marked_days_ago:
            color, alpha = P_L4, 1
        elif past_levels and days_ago in past_levels:
            color, alpha = past_levels[days_ago], 1
        else:
            color, alpha = P_EMPTY, 1
        divs.append(
            f'<div style="position:absolute;left:{x + off:.2f}px;top:{y + off:.2f}px;'
            f'width:{side}px;height:{side}px;border-radius:1.94px;'
            f'background:{color};opacity:{alpha}"></div>'
        )
        if days_ago == 0:
            inset = (pitch - pitch * 0.98) / 2
            divs.append(
                f'<div style="position:absolute;left:{x + inset:.2f}px;top:{y + inset:.2f}px;'
                f'width:{pitch * 0.98:.2f}px;height:{pitch * 0.98:.2f}px;border-radius:2.15px;'
                f'border:0.84px solid {ON_SURFACE_VARIANT}"></div>'
            )
    # month labels centered under each section
    total = sum(len(w) for _, w in sections) + (len(sections) - 1) * 1.5
    for m, weeks in sections:
        cx = (starts[m] + len(weeks) / 2) * pitch
        label = MONTHS_RU[m[1] - 1]
        divs.append(
            f'<div style="position:absolute;left:{cx:.1f}px;top:{7 * pitch + 2}px;'
            f'transform:translateX(-50%);font-size:10px;color:{ON_SURFACE_VARIANT};white-space:nowrap">{label}</div>'
        )
    w = total * pitch
    return (f'<div style="position:relative;width:{w:.0f}px;height:{7 * pitch + 16}px;overflow:hidden">'
            + "".join(divs) + "</div>")


def mini_grid_html(marked_days_ago):
    """HabitListScreen MiniGrid: 14 dots, 9dp circles, 3dp gap, oldest left."""
    dots = []
    for i in range(13, -1, -1):
        color = P_L4 if i in marked_days_ago else P_EMPTY
        dots.append(f'<div style="width:9px;height:9px;border-radius:50%;background:{color}"></div>')
    return f'<div style="display:flex;gap:3px;margin-top:8px">{"".join(dots)}</div>'


def widget_grid_html(marked_days_ago, widget_w=348, widget_h=150):
    """GridBitmapRenderer + GridCalculator.fitColumns: cell = gridHeight/7 (big cells),
    as many weekly columns as width fits once section gaps are accounted (12..53),
    so the grid fills the whole widget — for a typical widget that is a few months.
    Square 0.85, corner 0.22, empty alpha .35, future .20, 1.5-unit section gap."""
    name_row, paddings = 22, 8
    label_strip = (widget_h - name_row) * 0.18
    grid_h = widget_h - name_row - label_strip - paddings
    cell = grid_h / 7

    # fitColumns: cell = height/7, columns 12..53; on real devices the window
    # lands near the minimum, so the widget shows only a few recent months.
    columns = 12
    dates = build_dates(columns)
    sections = month_sections(dates)
    starts = section_starts(sections)
    total = width_units(sections)
    ox = paddings / 2 + ((widget_w - paddings) - total * cell) / 2
    oy = name_row + (grid_h - cell * 7) / 2
    half = cell * 0.85 / 2
    r = cell * 0.85 * 0.22
    divs = []
    for i, d in enumerate(dates):
        m = (d.year, d.month)
        if m not in starts:
            continue
        sec_i = [j for j, s in enumerate(sections) if s[0] == m][0]
        local = sections[sec_i][1].index(i // 7)
        cx = ox + (starts[m] + local) * cell + cell / 2
        cy = oy + (i % 7) * cell + cell / 2
        days_ago = (TODAY - d).days
        if days_ago < 0:
            color, alpha = P_EMPTY, 0.20
        elif days_ago in marked_days_ago:
            color, alpha = P_L4, 1
        else:
            color, alpha = P_EMPTY, 0.35
        divs.append(
            f'<div style="position:absolute;left:{cx - half:.2f}px;top:{cy - half:.2f}px;'
            f'width:{half * 2:.2f}px;height:{half * 2:.2f}px;border-radius:{r:.2f}px;'
            f'background:{color};opacity:{alpha}"></div>'
        )
        if days_ago == 0:
            oh = cell * 0.95 / 2
            orr = cell * 0.95 * 0.22
            divs.append(
                f'<div style="position:absolute;left:{cx - oh:.2f}px;top:{cy - oh:.2f}px;'
                f'width:{oh * 2:.2f}px;height:{oh * 2:.2f}px;border-radius:{orr:.2f}px;'
                f'border:{cell * 0.08:.2f}px solid {ON_SURFACE}"></div>'
            )
    for m, weeks in sections:
        cx = ox + (starts[m] + len(weeks) / 2) * cell
        divs.append(
            f'<div style="position:absolute;left:{cx:.1f}px;top:{oy + 7 * cell + 1}px;'
            f'transform:translateX(-50%);font-size:9px;color:{ON_SURFACE_VARIANT};white-space:nowrap">'
            f'{MONTHS_RU[m[1] - 1]}</div>'
        )
    return (f'<div style="position:relative;width:{widget_w}px;height:{widget_h - 26}px">'
            + "".join(divs) + "</div>")


def phone(inner):
    return f'<div class="phone">{inner}</div>'


def topbar(title="", back=False, edit=False):
    parts = ['<div class="topbar">']
    if back:
        parts.append(f'<div class="iconbtn">{icon("back", ON_SURFACE_VARIANT)}</div>')
    parts.append(f'<div class="title">{title}</div>')
    if edit:
        parts.append(f'<div class="iconbtn">{icon("edit", ON_SURFACE_VARIANT)}</div>')
    parts.append("</div>")
    return "".join(parts)


def fab():
    return f'<div class="fab">{icon("add", ON_PRIMARY_CONTAINER)}</div>'


def hcard(name, mini_marks, marked, archived=False):
    toggle = f'<div class="iconbtn{" primary" if marked else ""}">{icon("check" if marked else "add", PRIMARY if marked else ON_SURFACE_VARIANT)}</div>' if not archived else ""
    return (f'<div class="card" style="display:flex;align-items:center;padding:12px 12px 12px 12px">'
            f'<div style="flex:1"><div class="minititle">{html.escape(name)}</div>'
            f'{mini_grid_html(mini_marks)}</div>{toggle}'
            f'<div class="iconbtn">{icon("more", ON_SURFACE_VARIANT)}</div></div>')


def otf(label, value="", cursor=False, dark_bg=BG):
    cur = '<div class="cursor"></div>' if cursor else ""
    return (f'<div class="otf" style="background:{dark_bg}"><div class="flabel2" style="background:{dark_bg}">{label}</div>'
            f'<div class="val">{value}</div>{cur}</div>')


def pal_swatches(selected="green"):
    out = ['<div style="display:flex;gap:8px">']
    for pid, cols in ALL_PALETTES_DARK.items():
        dots = "".join(f'<div class="pd" style="background:{c}"></div>' for c in cols)
        out.append(f'<div class="palsw{" on" if pid == selected else ""}">{dots}</div>')
    out.append("</div>")
    return "".join(out)


def radio(label, on):
    return f'<div style="display:flex;align-items:center;gap:8px"><div class="radio{" on" if on else ""}"></div><div style="font-size:16px;color:{ON_SURFACE}">{label}</div></div>'


S = {}

# 1. Список привычек
S[1] = phone(
    topbar("Daygrid")
    + f'<div class="lc">{hcard("gym", {0, 1, 8, 13}, True)}{hcard("deily", {5, 12}, False)}'
    + f'<div style="font-size:14px;font-weight:500;color:{ON_SURFACE_VARIANT};margin-top:12px">Архив</div>'
    + hcard("read (в архиве)", {2, 7}, False, archived=True)
    + "</div>" + fab()
)

# 2. Список с открытым меню «Ещё»
S[2] = phone(
    topbar("Daygrid")
    + f'<div class="lc" style="filter:blur(0)">{hcard("read (в архиве)", {2, 7}, False, archived=True)}</div>'
    + f'<div class="menu"><div class="mi">{icon("edit", ON_SURFACE_VARIANT)}Редактировать</div>'
    + f'<div class="mi">Из архива</div><div class="mi">Удалить</div></div>'
)

# 3. Пустое состояние
S[3] = phone(
    topbar("Daygrid")
    + f'<div style="position:absolute;inset:64px 0 0;padding:32px;display:flex;flex-direction:column;'
    f'align-items:center;justify-content:center;gap:8px">'
    + f'<div class="minititle">Пока нет привычек</div>'
    + f'<div class="bodymed">Нажмите +, чтобы создать первую</div></div>' + fab()
)

# 4. Детали привычки (gym, boolean, отмечено сегодня)
gym_marks = {0, 1, 8, 46, 60}
stats_col = (f'<div style="display:flex;flex-direction:column;align-items:flex-end;gap:2px" class="bodysm">'
             f'<div style="color:{ON_SURFACE_VARIANT}">Активных дней: 5</div>'
             f'<div style="color:{ON_SURFACE_VARIANT}">Макс. серия: 2</div>'
             f'<div style="color:{PRIMARY}">Серия: 2</div></div>')
S[4] = phone(
    topbar("gym", back=True, edit=True)
    + f'<div class="lc" style="overflow:auto">'
    # TodayCard
    + f'<div class="card"><div style="display:flex;align-items:center;padding:16px">'
    + f'<div class="minititle" style="flex:1">Сегодня</div>'
    + f'<div class="btn" style="padding:0 24px">Снять отметку</div></div></div>'
    # StatsCard
    + f'<div class="card"><div style="display:flex;align-items:center;padding:12px 16px">'
    + f'<div class="minititle" style="flex:1">5 дней за последний год</div>{stats_col}</div></div>'
    # YearGrid
    + year_grid_html(gym_marks)
    + "</div>"
)

# 5. Удалённая привычка
S[5] = phone(
    topbar("", back=True)
    + f'<div class="center" style="position:absolute;inset:64px 0 0"><div class="bodymed">Привычка больше не существует</div></div>'
)

# 6. Диалог ввода значения
S[6] = phone(
    topbar("gym", back=True, edit=True)
    + f'<div class="dim"><div class="dialog"><div class="dtitle">Введите значение</div>'
    + f'<div class="otf" style="background:{SURFACE_CONTAINER_HIGH}">'
    + f'<div class="flabel" style="background:{SURFACE_CONTAINER_HIGH}">Значение</div>'
    + f'<div class="val">7.5</div></div>'
    + f'<div class="drow"><div class="tbtn" style="color:{ON_SURFACE_VARIANT}">Отмена</div>'
    + f'<div class="tbtn">ОК</div></div></div></div>'
)

# 7. Диалог удаления
S[7] = phone(
    topbar("gym", back=True, edit=True)
    + f'<div class="dim"><div class="dialog"><div class="dtitle">Удалить привычку?</div>'
    + f'<div class="dtext">История отметок будет удалена.</div>'
    + f'<div class="drow"><div class="tbtn" style="color:{ON_SURFACE_VARIANT}">Отмена</div>'
    + f'<div class="tbtn err">Удалить</div></div></div></div>'
)

# 8. Создание привычки (тип «Количество» выбран)
S[8] = phone(
    topbar("Новая привычка")
    + f'<div class="lc">'
    + otf("Название", "Пить воду", cursor=True)
    + f'<div class="formlabel" style="margin-top:4px">Тип</div>'
    + f'<div style="display:flex;gap:16px;align-items:center">{radio("Да / нет", False)}{radio("Количество", True)}</div>'
    + f'<div class="formlabel" style="margin-top:4px">Цветовая схема</div>'
    + pal_swatches("orange")
    + otf("Цель за день", "2")
    + f'<div class="btn">Сохранить</div></div>'
)

# 9. Редактирование
S[9] = phone(
    topbar("Редактировать")
    + f'<div class="lc">'
    + otf("Название", "gym")
    + f'<div class="formlabel" style="margin-top:4px">Тип</div>'
    + f'<div style="display:flex;gap:16px;align-items:center">{radio("Да / нет", True)}{radio("Количество", False)}</div>'
    + f'<div class="formlabel" style="margin-top:4px">Цветовая схема</div>'
    + pal_swatches("green")
    + f'<div class="btn">Сохранить</div>'
    + f'<div style="display:flex;gap:16px"><div class="tbtn" style="margin-left:-12px">В архив</div>'
    + f'<div class="tbtn err">Удалить</div></div></div>'
)

# 10. Configure (выбор привычки для виджета)
def crow(name, palette):
    dots = "".join(
        f'<div style="width:12px;height:12px;border-radius:50%;background:{c}"></div>'
        for c in ALL_PALETTES_DARK[palette]
    )
    return (f'<div class="card"><div style="display:flex;align-items:center;gap:12px;padding:16px">'
            f'<div style="display:flex;gap:3px">{dots}</div>'
            f'<div style="font-size:16px;color:{ON_SURFACE}">{name}</div></div></div>')


S[10] = phone(
    topbar("Выберите привычку")
    + f'<div class="lc">{crow("gym", "green")}{crow("deily", "blue")}</div>'
)

# 11. Виджеты (4 состояния) — GridBitmapRenderer constants
S[11] = phone(
    f'<div class="wallpaper">'
    + f'<div class="hint">норма</div>'
    + f'<div class="widget"><div class="wname">gym</div>{widget_grid_html(gym_marks)}</div>'
    + f'<div class="hint">архив</div>'
    + f'<div class="widget"><div class="wname">read (в архиве)</div>{widget_grid_html({30, 60, 75, 88})}</div>'
    + f'<div class="hint">удалена</div>'
    + f'<div class="widget"><div class="wmsg">Привычка удалена — нажмите, чтобы выбрать другую</div></div>'
    + f'<div class="hint">не настроен</div>'
    + f'<div class="widget"><div class="wmsg">Нажмите, чтобы выбрать привычку</div></div>'
    + "</div>"
)

SCREEN_DESCRIPTIONS = {
    1: "Карточки привычек с мини-сеткой 14 дней, отметка «сегодня», FAB",
    2: "Открытое меню «Ещё» карточки архива",
    3: "Пустое состояние первого запуска",
    4: "Сегодня, статистика и годовая сетка 53 недели с месяц-секциями",
    5: "Виджет ведёт сюда, если привычку удалили",
    6: "Диалог ввода значения для количественных привычек",
    7: "Диалог подтверждения удаления",
    8: "Тип, палитра, цель для количественных",
    9: "Те же поля + архив и удаление",
    10: "Привязка виджета к привычке",
    11: "Норма · архив · удалена · не настроен; GridBitmapRenderer",
}

css = CSS.replace("ON_SURFACE", ON_SURFACE).replace("PRIMARY_CONTAINER", PRIMARY_CONTAINER)
css = css.replace("PRIMARY", PRIMARY).replace("SURFACE_CONTAINER_HIGH", SURFACE_CONTAINER_HIGH)
css = css.replace("SURFACE_CONTAINER_LOW", SURFACE_CONTAINER_LOW).replace("SURFACE_CONTAINER", SURFACE_CONTAINER)
css = css.replace("ON_SURFACE_VARIANT", ON_SURFACE_VARIANT).replace("ON_PRIMARY_CONTAINER", ON_PRIMARY_CONTAINER)
css = css.replace("ON_PRIMARY", ON_PRIMARY).replace("OUTLINE", OUTLINE).replace("BG", BG)
css = css.replace("ERROR", ERROR)

SCREEN_FILES = {
    1: "01-list",
    2: "02-list-menu",
    3: "03-empty",
    4: "04-detail",
    5: "05-detail-deleted",
    6: "06-dialog-value",
    7: "07-dialog-delete",
    8: "08-create",
    9: "09-edit",
    10: "10-configure",
    11: "11-widgets",
}


def write_page(fname, title, body):
    parts = [
        "<!DOCTYPE html><html lang=\"ru\"><head><meta charset=\"utf-8\">",
        f"<title>{title}</title>",
        f"<style>{css}</style></head><body>",
        body,
        "</body></html>",
    ]
    with open(fname, "w", encoding="utf-8") as f:
        f.write("\n".join(parts))


# отдельный файл на каждый режим — удобно импортировать в Figma поштучно
import os

os.makedirs("real-ui", exist_ok=True)
for i in range(1, 12):
    title = f"Daygrid · {i} · {SCREEN_DESCRIPTIONS[i]}"
    label = f'<div class="screenlabel">{i} · {SCREEN_DESCRIPTIONS[i]}</div>'
    write_page(f"real-ui/{SCREEN_FILES[i]}.html", title, label + S[i])
print("written", len(SCREEN_FILES), "per-screen files into real-ui/")

# и одна сводная страница со всеми экранами
parts = [
    "<!DOCTYPE html><html lang=\"ru\"><head><meta charset=\"utf-8\">",
    "<title>Daygrid — точный UI приложения (Material 3, dark)</title>",
    f"<style>{css}</style></head><body>",
    "<h1>Daygrid — точный UI приложения</h1>",
    "<div class=\"sub\">Реплика реального Compose-интерфейса, Material 3 dark · v0.1.5 · "
    "для импорта в Figma (html.to.design) · 412×892dp</div>",
]
for i in range(1, 12):
    parts.append(f'<div class="screenlabel">{i} · {SCREEN_DESCRIPTIONS[i]}</div>')
    parts.append(S[i])
parts.append("</body></html>")
with open("real-ui.html", "w", encoding="utf-8") as f:
    f.write("\n".join(parts))
print("written real-ui.html (all screens)")
