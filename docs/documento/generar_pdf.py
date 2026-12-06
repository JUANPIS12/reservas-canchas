# -*- coding: utf-8 -*-
"""Genera el documento PDF del Proyecto Final (Reservas de Canchas)."""
import os
from PIL import Image as PILImage
from reportlab.lib.pagesizes import letter
from reportlab.lib.units import inch, cm
from reportlab.lib import colors
from reportlab.lib.styles import ParagraphStyle
from reportlab.lib.enums import TA_CENTER, TA_JUSTIFY, TA_LEFT
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.platypus import (BaseDocTemplate, PageTemplate, Frame, Paragraph, Spacer, PageBreak,
                                Table, TableStyle, Image, KeepTogether, CondPageBreak)
from reportlab.platypus.tableofcontents import TableOfContents
from reportlab.graphics.shapes import Drawing, Rect, String, Line, Polygon
from reportlab.graphics import renderPDF

CAP = "/mnt/user-data/outputs"
SALIDA = "/home/claude/doc/Proyecto_Final_Reservas_Canchas.pdf"

F = "/usr/share/fonts/truetype/liberation/"
pdfmetrics.registerFont(TTFont("Sans", F + "LiberationSans-Regular.ttf"))
pdfmetrics.registerFont(TTFont("Sans-B", F + "LiberationSans-Bold.ttf"))
pdfmetrics.registerFont(TTFont("Sans-I", F + "LiberationSans-Italic.ttf"))
pdfmetrics.registerFont(TTFont("Sans-BI", F + "LiberationSans-BoldItalic.ttf"))
pdfmetrics.registerFont(TTFont("Mono", "/usr/share/fonts/truetype/dejavu/DejaVuSansMono.ttf"))
from reportlab.pdfbase.pdfmetrics import registerFontFamily
registerFontFamily("Sans", normal="Sans", bold="Sans-B", italic="Sans-I", boldItalic="Sans-BI")

VERDE = colors.HexColor("#14532d")
VERDE2 = colors.HexColor("#15803d")
VERDE_CLARO = colors.HexColor("#dcfce7")
GRIS = colors.HexColor("#475569")
GRIS_CLARO = colors.HexColor("#f1f5f9")
ROJO_UV = colors.HexColor("#c8102e")

# ---------------------------------------------------------------- estilos
base = ParagraphStyle("base", fontName="Sans", fontSize=11, leading=15.5, alignment=TA_JUSTIFY,
                      spaceAfter=7, textColor=colors.HexColor("#1e293b"))
h1 = ParagraphStyle("h1", parent=base, fontName="Sans-B", fontSize=17, leading=21, textColor=VERDE,
                    spaceBefore=4, spaceAfter=10, alignment=TA_LEFT)
h2 = ParagraphStyle("h2", parent=base, fontName="Sans-B", fontSize=13, leading=17, textColor=VERDE2,
                    spaceBefore=10, spaceAfter=6, alignment=TA_LEFT, keepWithNext=1)
vineta = ParagraphStyle("vineta", parent=base, leftIndent=16, bulletIndent=4, spaceAfter=4)
celda = ParagraphStyle("celda", parent=base, fontSize=9.5, leading=12.5, alignment=TA_LEFT, spaceAfter=0)
celda_b = ParagraphStyle("celda_b", parent=celda, fontName="Sans-B", textColor=colors.white)
pie_img = ParagraphStyle("pie_img", parent=base, fontName="Sans-I", fontSize=9.5, leading=12,
                         alignment=TA_CENTER, textColor=GRIS, spaceBefore=3, spaceAfter=12)
codigo = ParagraphStyle("codigo", parent=base, fontName="Mono", fontSize=9, leading=12.5,
                        backColor=GRIS_CLARO, borderPadding=(6, 8, 6, 8), alignment=TA_LEFT,
                        spaceBefore=4, spaceAfter=10, leftIndent=8, rightIndent=8)
toc1 = ParagraphStyle("toc1", parent=base, fontName="Sans", fontSize=11, leftIndent=10, spaceAfter=2)


def P(t, s=base):
    return Paragraph(t, s)


def V(t):
    return Paragraph(t, vineta, bulletText="•")


def H1(t):
    p = Paragraph(t, h1)
    p._toc = t
    return p


def tabla(filas, anchos, encabezado=True, zebra=True):
    datos = []
    for i, f in enumerate(filas):
        estilo = celda_b if (encabezado and i == 0) else celda
        datos.append([Paragraph(str(c), estilo) for c in f])
    t = Table(datos, colWidths=anchos, repeatRows=1 if encabezado else 0)
    est = [("VALIGN", (0, 0), (-1, -1), "TOP"),
           ("GRID", (0, 0), (-1, -1), 0.4, colors.HexColor("#cbd5e1")),
           ("TOPPADDING", (0, 0), (-1, -1), 4), ("BOTTOMPADDING", (0, 0), (-1, -1), 4),
           ("LEFTPADDING", (0, 0), (-1, -1), 5), ("RIGHTPADDING", (0, 0), (-1, -1), 5)]
    if encabezado:
        est.append(("BACKGROUND", (0, 0), (-1, 0), VERDE))
    if zebra:
        for i in range(1 if encabezado else 0, len(filas)):
            if i % 2 == 0:
                est.append(("BACKGROUND", (0, i), (-1, i), GRIS_CLARO))
    t.setStyle(TableStyle(est))
    return t


def captura(nombre, pie, max_alto=7.2 * inch, max_ancho=6.5 * inch):
    ruta = os.path.join(CAP, nombre)
    w, h = PILImage.open(ruta).size
    esc = min(max_ancho / w, max_alto / h)
    img = Image(ruta, width=w * esc, height=h * esc)
    img.hAlign = "CENTER"
    marco = Table([[img]], colWidths=[w * esc + 4])
    marco.setStyle(TableStyle([("BOX", (0, 0), (-1, -1), 0.6, colors.HexColor("#cbd5e1")),
                               ("LEFTPADDING", (0, 0), (-1, -1), 2), ("RIGHTPADDING", (0, 0), (-1, -1), 2),
                               ("TOPPADDING", (0, 0), (-1, -1), 2), ("BOTTOMPADDING", (0, 0), (-1, -1), 2)]))
    return KeepTogether([marco, P(pie, pie_img)])


# ------------------------------------------------------- diagramas vectoriales
def caja(d, x, y, w, h, titulo, sub, fondo, borde, txt=colors.white):
    d.add(Rect(x, y, w, h, rx=6, ry=6, fillColor=fondo, strokeColor=borde, strokeWidth=1.2))
    d.add(String(x + w / 2, y + h - 17, titulo, fontName="Sans-B", fontSize=10.5, fillColor=txt,
                 textAnchor="middle"))
    for i, linea in enumerate(sub):
        d.add(String(x + w / 2, y + h - 31 - i * 12, linea, fontName="Sans", fontSize=8.3, fillColor=txt,
                     textAnchor="middle"))


def flecha(d, x1, y1, x2, y2, color=GRIS, ancho=1.3, etiqueta=None, dx=4, dy=0):
    d.add(Line(x1, y1, x2, y2, strokeColor=color, strokeWidth=ancho))
    import math
    ang = math.atan2(y2 - y1, x2 - x1)
    L, a = 7, 0.42
    p1 = (x2 - L * math.cos(ang - a), y2 - L * math.sin(ang - a))
    p2 = (x2 - L * math.cos(ang + a), y2 - L * math.sin(ang + a))
    d.add(Polygon([x2, y2, p1[0], p1[1], p2[0], p2[1]], fillColor=color, strokeColor=color))
    if etiqueta:
        d.add(String((x1 + x2) / 2 + dx, (y1 + y2) / 2 + dy, etiqueta, fontName="Sans-I", fontSize=7.8,
                     fillColor=GRIS))


def diagrama_arquitectura():
    W, H = 470, 440
    d = Drawing(W, H)
    # contorno docker-compose
    d.add(Rect(8, 8, W - 16, 345, rx=10, ry=10, fillColor=colors.HexColor("#f8fafc"),
               strokeColor=colors.HexColor("#0ea5e9"), strokeWidth=1, strokeDashArray=[4, 3]))
    d.add(String(18, 340, "docker-compose  ·  red reservas-net", fontName="Sans-B", fontSize=8.5,
                 fillColor=colors.HexColor("#0369a1")))
    # usuario
    caja(d, 160, 380, 150, 46, "Usuario (navegador)", ["Cliente o Administrador"], colors.white, GRIS, GRIS)
    # frontend
    caja(d, 150, 280, 170, 50, "frontend  :8080", ["Thymeleaf + Bootstrap", "contenedor rc-frontend"],
         colors.HexColor("#334155"), colors.HexColor("#1e293b"))
    flecha(d, 235, 380, 235, 332, etiqueta="HTTP", dx=6)
    # gateway
    caja(d, 130, 190, 210, 54, "api-gateway  :8070", ["Spring Cloud Gateway (Web MVC)", "/api/**  (StripPrefix=1)"],
         ROJO_UV, colors.HexColor("#991b1b"))
    flecha(d, 235, 280, 235, 246, etiqueta="REST /api/...", dx=6)
    # servicios
    sy = 95
    caja(d, 22, sy, 136, 60, "usuarios-service", [":8081", "usuarios · login BCrypt"], VERDE, VERDE)
    caja(d, 167, sy, 136, 60, "canchas-service", [":8082", "canchas (dominio)"], VERDE, VERDE)
    caja(d, 312, sy, 136, 60, "reservas-service", [":8083", "reservas · pagos"], VERDE, VERDE)
    flecha(d, 180, 190, 90, 157, etiqueta="/api/usuarios/**", dx=-88, dy=6)
    flecha(d, 235, 190, 235, 157, etiqueta="/api/canchas/**", dx=5)
    flecha(d, 290, 190, 380, 157, etiqueta="/api/reservas/**, /api/pagos/**", dx=6, dy=6)
    # comunicación entre servicios
    flecha(d, 312, 118, 305, 118, color=colors.HexColor("#b45309"), ancho=1.6)
    d.add(Line(312, 118, 305, 118, strokeColor=colors.HexColor("#b45309"), strokeWidth=1.6))
    d.add(String(308, 80, "REST: precio y", fontName="Sans-I", fontSize=7.5, fillColor=colors.HexColor("#b45309"),
                 textAnchor="middle"))
    d.add(String(308, 71, "disponibilidad", fontName="Sans-I", fontSize=7.5, fillColor=colors.HexColor("#b45309"),
                 textAnchor="middle"))
    # base de datos
    caja(d, 150, 18, 170, 44, "PostgreSQL 16  (rc-postgres)", ["BD reservas_canchas · init.sql"],
         colors.HexColor("#1d4ed8"), colors.HexColor("#1e3a8a"))
    for x in (90, 235, 380):
        flecha(d, x, sy, 235 + (x - 235) * 0.35, 63, color=colors.HexColor("#1d4ed8"), ancho=1)
    d.add(String(395, 50, "JDBC / JPA", fontName="Sans-I", fontSize=7.8, fillColor=colors.HexColor("#1d4ed8")))
    return d


def diagrama_er():
    W, H = 470, 300
    d = Drawing(W, H)

    def entidad(x, y, w, nombre, etiqueta, campos, color):
        alto = 24 + 13 * len(campos) + 6
        d.add(Rect(x, y, w, alto, fillColor=colors.white, strokeColor=color, strokeWidth=1.3))
        d.add(Rect(x, y + alto - 24, w, 24, fillColor=color, strokeColor=color))
        d.add(String(x + 8, y + alto - 16, nombre, fontName="Sans-B", fontSize=10, fillColor=colors.white))
        d.add(String(x + w - 8, y + alto - 16, etiqueta, fontName="Sans", fontSize=8, fillColor=colors.white,
                     textAnchor="end"))
        for i, c in enumerate(campos):
            fuente = "Sans-B" if c.startswith(("PK", "FK")) else "Sans"
            d.add(String(x + 8, y + alto - 37 - 13 * i, c, fontName=fuente, fontSize=8.3,
                         fillColor=colors.HexColor("#1e293b")))
        return alto

    entidad(10, 170, 140, "usuarios", "Tabla A",
            ["PK id", "nombre", "email (UNIQUE)", "telefono", "password (BCrypt)", "rol", "creado_en"], VERDE)
    entidad(320, 185, 140, "canchas", "Tabla B",
            ["PK id", "nombre (UNIQUE)", "tipo", "precio_hora", "descripcion", "activa"], VERDE)
    entidad(165, 150, 140, "reservas", "Tabla C",
            ["PK id", "FK usuario_id", "FK cancha_id", "fecha", "hora_inicio", "hora_fin", "valor_total",
             "estado", "creado_en"], ROJO_UV)
    entidad(165, 10, 140, "pagos", "Tabla D",
            ["PK id", "FK reserva_id", "FK usuario_id", "valor", "metodo", "fecha_pago"], colors.HexColor("#1d4ed8"))
    # relaciones
    rojo = colors.HexColor("#b91c1c")
    flecha(d, 165, 228, 150, 228, color=rojo)
    d.add(String(150, 240, "N:1", fontName="Sans-B", fontSize=7.5, fillColor=rojo))
    flecha(d, 305, 228, 320, 228, color=rojo)
    d.add(String(305, 240, "N:1", fontName="Sans-B", fontSize=7.5, fillColor=rojo))
    flecha(d, 235, 118, 235, 150, color=colors.HexColor("#1d4ed8"))
    d.add(String(240, 130, "N : 1  (fk_pagos_reserva)", fontName="Sans-B", fontSize=7.5,
                 fillColor=colors.HexColor("#1d4ed8")))
    d.add(Line(165, 60, 80, 60, strokeColor=colors.HexColor("#1d4ed8"), strokeWidth=1.2))
    flecha(d, 80, 60, 80, 170, color=colors.HexColor("#1d4ed8"))
    d.add(String(86, 100, "N : 1", fontName="Sans-B", fontSize=7.5, fillColor=colors.HexColor("#1d4ed8")))
    d.add(String(86, 90, "(fk_pagos_usuario)", fontName="Sans", fontSize=7, fillColor=colors.HexColor("#1d4ed8")))
    d.add(String(320, 160, "fk_reservas_cancha", fontName="Sans", fontSize=7.3, fillColor=rojo))
    d.add(String(10, 160, "fk_reservas_usuario", fontName="Sans", fontSize=7.3, fillColor=rojo))
    return d


# ------------------------------------------------------------- plantilla
class Documento(BaseDocTemplate):
    def __init__(self, ruta, **kw):
        super().__init__(ruta, pagesize=letter, leftMargin=1 * inch, rightMargin=1 * inch,
                         topMargin=0.95 * inch, bottomMargin=0.9 * inch,
                         title="Proyecto Final - Sistema de Reservas de Canchas Deportivas",
                         author="Juan Pablo Osorio, Jhoan Manuel Londoño",
                         subject="Desarrollo de Software III - Universidad del Valle, Sede Tuluá", **kw)
        marco = Frame(self.leftMargin, self.bottomMargin, self.width, self.height, id="m")
        self.addPageTemplates([PageTemplate("portada", [marco], onPage=self._nada),
                               PageTemplate("normal", [marco], onPage=self._decorar)])

    def _nada(self, c, d):
        pass

    def _decorar(self, c, d):
        c.saveState()
        c.setStrokeColor(VERDE)
        c.setLineWidth(1.2)
        c.line(inch, letter[1] - 0.65 * inch, letter[0] - inch, letter[1] - 0.65 * inch)
        c.setFont("Sans", 8.5)
        c.setFillColor(GRIS)
        c.drawString(inch, letter[1] - 0.55 * inch, "Proyecto Final · Desarrollo de Software III")
        c.drawRightString(letter[0] - inch, letter[1] - 0.55 * inch, "Sistema de Reservas de Canchas Deportivas")
        c.drawString(inch, 0.55 * inch, "Universidad del Valle · Sede Tuluá · Tecnología en Sistemas")
        c.drawRightString(letter[0] - inch, 0.55 * inch, "Página %d" % d.page)
        c.restoreState()

    def afterFlowable(self, f):
        if hasattr(f, "_toc"):
            self.notify("TOCEntry", (0, f._toc, self.page))


# ------------------------------------------------------------- contenido
s = []
from reportlab.platypus import NextPageTemplate

# Portada
portada_t = ParagraphStyle("pt", parent=base, alignment=TA_CENTER, fontSize=12, leading=17)
s.append(Spacer(1, 0.1 * inch))
s.append(P("<font color='#c8102e'><b>UNIVERSIDAD DEL VALLE</b></font>", ParagraphStyle(
    "u", parent=portada_t, fontSize=18, leading=22)))
s.append(P("Sede Tuluá", portada_t))
s.append(P("Programa: Tecnología en Sistemas", portada_t))
s.append(Spacer(1, 0.25 * inch))
s.append(P("Desarrollo de Software III", ParagraphStyle("m", parent=portada_t, fontSize=14, fontName="Sans-B")))
s.append(Spacer(1, 0.4 * inch))
s.append(P("PROYECTO FINAL", ParagraphStyle("pf", parent=portada_t, fontSize=13, textColor=GRIS)))
s.append(Spacer(1, 0.1 * inch))
s.append(P("Sistema de Reservas de Canchas Deportivas", ParagraphStyle(
    "tit", parent=portada_t, fontName="Sans-B", fontSize=25, leading=31, textColor=VERDE)))
s.append(Spacer(1, 0.12 * inch))
s.append(P("Aplicación web basada en microservicios con Spring Boot, API Gateway, JPA, PostgreSQL y Docker",
           ParagraphStyle("st", parent=portada_t, fontSize=13, textColor=GRIS, leading=18)))
s.append(Spacer(1, 0.55 * inch))
s.append(P("<b>Integrantes</b>", portada_t))
s.append(P("Juan Pablo Osorio — 2380562-2724", portada_t))
s.append(P("Jhoan Manuel Londoño — 2380688-2724", portada_t))
s.append(Spacer(1, 0.3 * inch))
s.append(P("<b>Docente</b>", portada_t))
s.append(P("Mg(c). Juan Pablo Pinillos Reina", portada_t))
s.append(Spacer(1, 0.35 * inch))
s.append(P("Repositorio: <font color='#15803d'>https://github.com/JUANPIS12/reservas-canchas</font>",
           ParagraphStyle("r", parent=portada_t, fontSize=10.5)))
s.append(Spacer(1, 0.3 * inch))
s.append(P("Tuluá, Valle del Cauca · diciembre de 2026", portada_t))
s.append(NextPageTemplate("normal"))
s.append(PageBreak())

# Índice
s.append(P("Contenido", h1))
toc = TableOfContents()
toc.levelStyles = [toc1]
toc.dotsMinLevel = 0
s.append(toc)
s.append(PageBreak())

# 1
s.append(H1("1. Descripción del problema"))
s.append(P("<b>Contexto.</b> En Tuluá, como en muchas ciudades intermedias del Valle del Cauca, los complejos "
           "deportivos alquilan sus canchas de fútbol 5, microfútbol y voleibol por horas. Es un negocio de alta "
           "demanda en las tardes y noches, cuando los grupos de amigos, equipos aficionados y empresas organizan "
           "sus partidos."))
s.append(P("<b>Situación actual.</b> En la mayoría de estos negocios las reservas se toman por WhatsApp, llamada "
           "telefónica o en un cuaderno. Esto genera problemas frecuentes:"))
for t in ["<b>Reservas cruzadas:</b> dos grupos llegan a jugar en la misma cancha a la misma hora porque se "
          "anotaron en canales distintos.",
          "<b>Falta de control de pagos:</b> no se sabe con certeza quién abonó, quién pagó completo y cuánto se "
          "recaudó en el día.",
          "<b>Información dispersa:</b> el administrador no tiene una vista clara de qué canchas están libres, "
          "cuáles están en mantenimiento ni del historial de cada cliente.",
          "<b>Dependencia de una persona:</b> si quien maneja el WhatsApp no está disponible, nadie puede "
          "confirmar una reserva."]:
    s.append(V(t))
s.append(P("<b>Usuario final.</b> El sistema tiene dos tipos de usuario: el <b>cliente</b>, que consulta las canchas "
           "disponibles, reserva un horario, ve sus reservas y registra sus pagos; y el <b>administrador</b> del "
           "complejo, que gestiona canchas, usuarios, reservas y pagos, y consulta los indicadores del negocio."))
s.append(P("<b>Necesidad que resuelve.</b> Centralizar en una sola aplicación web las reservas y los pagos, "
           "garantizando que <b>nunca se acepten dos reservas que se crucen</b> en la misma cancha, calculando "
           "automáticamente el valor a pagar y dejando registro de cada abono."))

# 2
s.append(H1("2. Objetivo general de la aplicación"))
s.append(P("Desarrollar una aplicación web basada en microservicios que permita <b>gestionar las reservas y los "
           "pagos de las canchas de un complejo deportivo</b>, con persistencia de datos en PostgreSQL mediante "
           "JPA y relaciones entre entidades, y con despliegue de todos sus componentes mediante Docker y "
           "docker-compose."))

# 3
s.append(H1("3. Objetivos específicos"))
for t in ["<b>Diseñar la estructura de base de datos</b> con cuatro tablas relacionadas (usuarios, canchas, "
          "reservas y pagos), donde reservas tiene llaves foráneas a usuarios y canchas, y pagos tiene llaves "
          "foráneas a reservas y usuarios, mapeadas con <i>@ManyToOne</i> en JPA.",
          "<b>Implementar un API REST</b> con CRUD completo de usuarios, canchas, reservas y pagos, siguiendo el "
          "patrón DTO + Service + Repository y con manejo uniforme de errores (400, 401, 404, 409, 503).",
          "<b>Integrar los microservicios con el patrón API Gateway</b> (Spring Cloud Gateway), de modo que el "
          "frontend tenga un único punto de entrada, y comunicar reservas-service con canchas-service por REST.",
          "<b>Aplicar reglas de negocio</b>: impedir el cruce de horarios, validar el horario de atención, calcular "
          "el valor de la reserva y confirmarla automáticamente al completar su pago.",
          "<b>Construir una interfaz web</b> con Thymeleaf que ofrezca menú de navegación, listados y formularios "
          "de registro, con permisos diferentes para clientes y administradores.",
          "<b>Contenerizar los servicios con Docker y orquestarlos con docker-compose</b>, de forma que todo el "
          "sistema se ejecute con un solo comando y cargue datos iniciales automáticamente."]:
    s.append(V(t))

# 4
s.append(H1("4. Justificación de la aplicación"))
s.append(P("<b>¿Por qué se eligió esta temática?</b> Es un problema cercano y fácil de verificar: cualquier persona "
           "que haya intentado alquilar una cancha conoce la incertidumbre de no saber si el horario quedó "
           "realmente apartado. Además, la temática exige exactamente los elementos técnicos del curso: varias "
           "entidades relacionadas, reglas de negocio reales y separación natural en servicios (usuarios, "
           "canchas y reservas)."))
s.append(P("<b>¿Qué problema real resuelve?</b> Elimina las reservas cruzadas, porque el sistema valida en la base "
           "de datos cada nuevo horario contra las reservas activas de la misma cancha; da trazabilidad de los "
           "pagos y del saldo pendiente de cada reserva; y permite que el cliente reserve sin depender de que "
           "alguien le conteste un mensaje."))
s.append(P("<b>¿Quién lo usaría?</b> Los administradores de complejos deportivos pequeños y medianos de la región, "
           "y sus clientes: grupos de amigos, equipos de torneos aficionados, colegios y empresas que alquilan "
           "canchas de manera recurrente."))
s.append(P("<b>¿Por qué microservicios?</b> Cada parte del negocio cambia a un ritmo distinto: la gestión de "
           "usuarios casi no cambia, el catálogo de canchas cambia poco y las reservas concentran la lógica y la "
           "carga. Separarlos permite desplegar, escalar y mantener cada uno de forma independiente."))

# 5
s.append(H1("5. Patrón de microservicio utilizado"))
s.append(P("<b>Patrón principal: API Gateway.</b> Se implementó con <b>Spring Cloud Gateway (variante Web MVC)</b>. "
           "El gateway es el único punto de entrada del sistema: el frontend no conoce la dirección de ningún "
           "microservicio, solo la del gateway (puerto 8070). Según la ruta, el gateway reenvía la petición al "
           "servicio correspondiente y le quita el prefijo <i>/api</i>:"))
s.append(tabla([["Ruta en el gateway", "Microservicio destino", "Ruta interna"],
                ["/api/usuarios/**", "usuarios-service (8081)", "/usuarios/**"],
                ["/api/canchas/**", "canchas-service (8082)", "/canchas/**"],
                ["/api/reservas/**", "reservas-service (8083)", "/reservas/**"],
                ["/api/pagos/**", "reservas-service (8083)", "/pagos/**"]],
               [2.1 * inch, 2.4 * inch, 2.0 * inch]))
s.append(Spacer(1, 8))
s.append(P("<b>Ventajas obtenidas:</b> el frontend queda desacoplado de la topología interna; las direcciones de "
           "los servicios se configuran por variables de entorno (en Docker se usan los nombres de los "
           "contenedores); y los mensajes de error de cada servicio llegan intactos al cliente, como se verificó "
           "con Postman (19/19 pruebas a través del gateway)."))
s.append(P("<b>Patrón DTO + Service + Repository.</b> Cada microservicio está organizado en capas: "
           "<i>controller</i> (recibe y valida las peticiones REST), <i>dto</i> (records de entrada y salida, por "
           "ejemplo la respuesta de usuario nunca incluye la contraseña), <i>service</i> (reglas de negocio y "
           "transacciones), <i>repository</i> (Spring Data JPA) y <i>entity</i> (mapeo JPA). Los errores se "
           "centralizan en un <i>@RestControllerAdvice</i> que responde siempre con el mismo formato JSON."))
s.append(P("<b>Comunicación síncrona entre servicios (REST).</b> Al crear o editar una reserva, reservas-service "
           "consulta a canchas-service con <i>RestClient</i> el precio por hora y si la cancha está activa. Si "
           "canchas-service no responde, se devuelve un error 503 con un mensaje claro."))
s.append(P("<b>Decisión de diseño sobre la base de datos.</b> Se evaluaron dos enfoques: una base de datos por "
           "servicio (microservicios \"puros\") o una base compartida donde cada servicio solo escribe en sus "
           "propias tablas. Se eligió la <b>base compartida</b> porque el enunciado exige llaves foráneas reales "
           "entre las tablas C y D y las tablas A y B; con bases separadas esas llaves no podrían existir. Para "
           "mantener la separación, reservas-service mapea <i>usuarios</i> y <i>canchas</i> como entidades de "
           "<b>solo lectura</b> (<i>@Immutable</i>) y nunca las modifica."))
s.append(P("<b>Service Discovery (Eureka) y Circuit Breaker</b> eran opcionales y no se incluyeron en esta versión; "
           "quedan como trabajo futuro (ver recomendaciones)."))

# 6
s.append(CondPageBreak(6.5 * inch))
s.append(H1("6. Arquitectura general"))
s.append(P("La aplicación está compuesta por seis contenedores orquestados con docker-compose dentro de una red "
           "propia (<i>reservas-net</i>). El navegador solo habla con el frontend; el frontend solo habla con el "
           "API Gateway; el gateway reparte las peticiones a los tres microservicios, que persisten en "
           "PostgreSQL mediante JPA."))
dg = diagrama_arquitectura()
s.append(KeepTogether([dg, P("Figura 1. Diagrama de arquitectura del sistema.", pie_img)]))
s.append(P("Componentes", h2))
s.append(tabla([["Contenedor", "Puerto", "Tecnología", "Responsabilidad"],
                ["rc-frontend", "8080", "Spring Boot + Thymeleaf + Bootstrap",
                 "Interfaz web: login, registro, menú, listados y formularios."],
                ["rc-api-gateway", "8070", "Spring Cloud Gateway (Web MVC)",
                 "Punto de entrada único /api/**; enruta a cada microservicio."],
                ["rc-usuarios-service", "8081", "Spring Boot, Web, Data JPA",
                 "Usuarios (tabla A), contraseñas BCrypt y login. <b>Servicio de usuarios/autenticación.</b>"],
                ["rc-canchas-service", "8082", "Spring Boot, Web, Data JPA",
                 "Canchas (tabla B). <b>Servicio principal de dominio.</b>"],
                ["rc-reservas-service", "8083", "Spring Boot, Web, Data JPA, RestClient",
                 "Reservas (tabla C) y pagos (tabla D). <b>Servicio de entidad secundaria.</b>"],
                ["rc-postgres", "interno", "PostgreSQL 16",
                 "Base de datos reservas_canchas; esquema y datos iniciales desde init.sql."]],
               [1.45 * inch, 0.65 * inch, 1.75 * inch, 2.65 * inch]))

s.append(CondPageBreak(4 * inch))
s.append(P("Modelo de datos (JPA y relaciones)", h2))
s.append(P("La base de datos tiene las cuatro tablas exigidas. Las relaciones se mapean con <i>@ManyToOne</i> y "
           "existen como llaves foráneas reales en PostgreSQL (ver la captura de <i>psql</i> en el anexo)."))
s.append(KeepTogether([diagrama_er(), P("Figura 2. Modelo entidad-relación.", pie_img)]))
s.append(tabla([["Tabla", "Rol en el enunciado", "Llaves foráneas"],
                ["usuarios", "Tabla A (principal)", "—"],
                ["canchas", "Tabla B (principal)", "—"],
                ["reservas", "Tabla C (relación, FK a A y B)", "fk_reservas_usuario -> usuarios(id)<br/>"
                                                               "fk_reservas_cancha -> canchas(id)"],
                ["pagos", "Tabla D (FK a A o B)", "fk_pagos_usuario -> usuarios(id)<br/>"
                                                  "fk_pagos_reserva -> reservas(id)"]],
               [1.1 * inch, 2.2 * inch, 3.2 * inch]))

s.append(P("API REST", h2))
s.append(tabla([["Recurso", "Endpoints (a través del gateway)", "CRUD"],
                ["Usuarios", "GET/POST /api/usuarios · GET/PUT/DELETE /api/usuarios/{id} · POST /api/usuarios/login",
                 "Completo"],
                ["Canchas", "GET/POST /api/canchas (?activa=true) · GET/PUT/DELETE /api/canchas/{id}", "Completo"],
                ["Reservas", "GET/POST /api/reservas (?canchaId, fecha, usuarioId) · GET/PUT/DELETE /api/reservas/{id}",
                 "Completo"],
                ["Pagos", "GET/POST /api/pagos (?reservaId) · GET/DELETE /api/pagos/{id}", "Crear, leer, eliminar"]],
               [0.9 * inch, 4.6 * inch, 1.0 * inch]))
s.append(Spacer(1, 6))
s.append(P("Se cumple el requisito de <b>CRUD completo en al menos 3 de las 4 entidades</b> (usuarios, canchas y "
           "reservas); los pagos no se editan a propósito, para conservar la trazabilidad del dinero."))

s.append(P("Reglas de negocio implementadas", h2))
for t in ["No se permite una reserva cuyo horario se cruce con otra reserva no cancelada de la misma cancha y "
          "fecha (409). Dos reservas \"pegadas\" (8:00-10:00 y 10:00-12:00) sí se permiten.",
          "Solo horas completas, dentro del horario de atención (06:00 a 23:00) y nunca en fechas pasadas (400).",
          "El valor total se calcula como horas × precio por hora consultado a canchas-service.",
          "No se puede reservar una cancha inactiva (en mantenimiento).",
          "Un pago no puede superar el saldo pendiente; el pago que completa el total cambia la reserva a "
          "CONFIRMADA. No se pueden registrar pagos en reservas canceladas.",
          "No se puede borrar un usuario o una cancha que tenga reservas: la llave foránea lo impide y el servicio "
          "responde 409 con un mensaje claro."]:
    s.append(V(t))

s.append(P("Despliegue con Docker", h2))
s.append(P("Cada servicio tiene un <b>Dockerfile multi-etapa</b>: la primera etapa compila con Maven sobre "
           "<i>maven:3.9-eclipse-temurin-21</i> y la segunda copia solo el JAR a una imagen liviana "
           "<i>eclipse-temurin:21-jre</i>. El archivo <b>docker-compose.yml</b> define los seis contenedores, la red, "
           "el volumen de datos, el chequeo de salud de PostgreSQL y las variables de entorno. El script "
           "<b>database/init.sql</b> crea las tablas con sus llaves foráneas y carga datos iniciales (4 usuarios, "
           "4 canchas, 5 reservas y 3 pagos). Todo el sistema se levanta con:"))
s.append(P("docker compose up --build", codigo))
s.append(tabla([["Usuario de prueba", "Contraseña", "Rol"],
                ["admin@canchas.com", "admin123", "ADMIN"],
                ["carlos@mail.com · laura@mail.com · andres@mail.com", "cliente123", "CLIENTE"]],
               [3.6 * inch, 1.4 * inch, 1.5 * inch]))

s.append(P("Pruebas realizadas", h2))
s.append(tabla([["Componente", "Pruebas automáticas (JUnit + Mockito)", "Pruebas Postman"],
                ["usuarios-service", "21", "12 / 12"],
                ["canchas-service", "19", "14 / 14"],
                ["reservas-service", "36", "26 / 26"],
                ["api-gateway", "1", "19 / 19 (local y en Docker)"],
                ["frontend", "7", "Verificación manual"],
                ["<b>Total</b>", "<b>84</b>", "<b>71 aserciones</b>"]],
               [2.0 * inch, 2.4 * inch, 2.1 * inch]))
s.append(Spacer(1, 4))
s.append(P("Las colecciones de Postman están en <i>docs/postman/</i> del repositorio y pueden ejecutarse de nuevo "
           "contra el sistema en Docker."))

s.append(P("Gestión del proyecto con Git y GitHub", h2))
s.append(P("Se trabajó con un flujo de ramas: <i>main</i> (versión entregable), <i>develop</i> (integración) y una "
           "rama <i>feature/...</i> por fase. Cada fase se integró a <i>develop</i> mediante un Pull Request "
           "(6 en total) y los commits siguen la convención <i>feat:</i>, <i>fix:</i>, <i>docs:</i>, <i>chore:</i>."))

# 7
s.append(PageBreak())
s.append(H1("7. Conclusiones finales del proyecto"))
s.append(P("Dificultades", h2))
for t in ["<b>Conflicto de puertos con PostgreSQL local.</b> El equipo de desarrollo tenía PostgreSQL instalado en "
          "Windows en el puerto 5432; el servicio se conectaba a esa instancia y fallaba la autenticación (el "
          "error aparecía en español, lo que delató que no era el contenedor). Se resolvió publicando el "
          "PostgreSQL de desarrollo en el puerto 5433 y, en docker-compose, sin publicar el puerto al host.",
          "<b>Puertos ocupados por otros programas.</b> El puerto 8090 previsto para el gateway estaba en uso, por "
          "lo que se cambió a 8070. También ocurrió que procesos de ejecuciones anteriores seguían ocupando el "
          "8081; se aprendió a identificarlos con <i>netstat</i> y cerrarlos con <i>taskkill</i>.",
          "<b>Versiones nuevas del ecosistema Spring.</b> Spring Boot 4 reorganizó módulos y paquetes de pruebas "
          "(por ejemplo <i>@WebMvcTest</i> y <i>@DataJpaTest</i>) y Spring Cloud cambió el nombre del starter del "
          "gateway. Fue necesario verificar la compatibilidad entre Spring Boot 4.2 y Spring Cloud 2026.0.",
          "<b>Llaves foráneas en microservicios.</b> Conciliar la independencia de los microservicios con las "
          "relaciones exigidas obligó a analizar alternativas y documentar la decisión de la base compartida con "
          "entidades de solo lectura."]:
    s.append(V(t))
s.append(P("Aprendizajes", h2))
for t in ["Diseñar un sistema dividido por responsabilidades y comunicar servicios mediante REST y un API Gateway.",
          "Modelar relaciones con JPA (<i>@ManyToOne</i>, entidades <i>@Immutable</i>) y escribir consultas JPQL "
          "para reglas de negocio como el cruce de horarios.",
          "Separar el contrato del API (DTOs) de las entidades, y centralizar el manejo de errores para dar "
          "respuestas claras y consistentes.",
          "Escribir pruebas automáticas por capa (repositorio, servicio y controlador) y pruebas de integración "
          "con Postman.",
          "Construir imágenes Docker multi-etapa, orquestar varios contenedores con docker-compose y cargar datos "
          "iniciales con un script SQL.",
          "Trabajar con Git de forma ordenada: ramas por funcionalidad, commits descriptivos y Pull Requests."]:
    s.append(V(t))
s.append(P("Recomendaciones", h2))
for t in ["Agregar <b>Service Discovery con Eureka</b> para no depender de direcciones fijas y permitir varias "
          "instancias de cada servicio.",
          "Proteger la llamada de reservas-service a canchas-service con un <b>Circuit Breaker (Resilience4j)</b> "
          "para tolerar fallos parciales.",
          "Reemplazar la sesión del frontend por <b>autenticación con JWT</b> validada en el gateway.",
          "Evolucionar hacia una <b>base de datos por servicio</b> con eventos (por ejemplo RabbitMQ) para mantener "
          "la consistencia, si el sistema crece.",
          "Configurar <b>integración continua</b> (GitHub Actions) que ejecute las 84 pruebas en cada Pull Request."]:
    s.append(V(t))
s.append(P("En conclusión, el proyecto cumple todos los requisitos del enunciado: arquitectura de microservicios con "
           "API Gateway, patrón DTO + Service + Repository, cuatro tablas con llaves foráneas mapeadas con JPA, API "
           "REST con CRUD completo, frontend con listados, formularios y menú, y despliegue completo con Docker y "
           "docker-compose, todo versionado en GitHub."))

# Anexo capturas
s.append(PageBreak())
s.append(H1("Anexo: capturas del sistema funcionando"))
caps = [
    ("fase6-login.png", "Captura 1. Pantalla de inicio de sesión del frontend."),
    ("fase6-inicio.png", "Captura 2. Inicio del administrador: menú de navegación, indicadores y próximas reservas."),
    ("fase6-listado.png", "Captura 3. Listado de reservas con estados; mensaje de reserva creada con valor calculado."),
    ("fase6-formulario.png", "Captura 4. Formulario de registro de una nueva reserva."),
    ("fase6-error-horario.png", "Captura 5. El sistema impide reservar un horario que se cruza con otra reserva (409)."),
    ("fase6-pago.png", "Captura 6. Registro de un pago con el saldo pendiente de la reserva."),
    ("fase6-reserva-confirmada.png", "Captura 7. Al completar el pago, la reserva pasa automáticamente a CONFIRMADA."),
    ("fase5-docker-desktop.png", "Captura 8. Docker Desktop con los contenedores del proyecto en ejecución."),
    ("fase5-docker-compose.png", "Captura 9. docker compose up: 4 imágenes construidas y contenedores iniciados."),
    ("fase5-docker-build.png", "Captura 10. Construcción de las imágenes a partir de los Dockerfile."),
    ("fase5-base-de-datos.png", "Captura 11. Tablas en PostgreSQL y llaves foráneas de reservas y pagos (psql)."),
    ("fase5-datos-iniciales.png", "Captura 12. Datos iniciales del init.sql consultados a través del gateway."),
    ("fase5-gateway-docker-postman.png", "Captura 13. Postman a través del API Gateway contra los contenedores: 19/19."),
    ("fase3-reservas-postman.png", "Captura 14. Pruebas de reservas y pagos (26/26) y log de la llave foránea."),
    ("fase2-canchas-postman.png", "Captura 15. Pruebas de canchas-service en Postman (14/14)."),
    ("fase1-usuarios-postman.png", "Captura 16. Pruebas de usuarios-service en Postman (12/12)."),
    ("fase6-tests-y-build.png", "Captura 17. Pruebas automáticas del frontend (7/7) y construcción con Docker."),
    ("fase7-github.png", "Captura 18. Repositorio en GitHub: 6 Pull Requests integrados, uno por fase."),
]
for archivo, pie in caps:
    s.append(captura(archivo, pie))

doc = Documento(SALIDA)
doc.multiBuild(s)
print("PDF generado:", SALIDA)
