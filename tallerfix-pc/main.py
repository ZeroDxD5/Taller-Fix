#!/usr/bin/env python3
"""
TallerFix PC - Herramienta de escritorio para talleres de reparacion de celulares.

Modulos integrados:
1. Deteccion automatica USB (ADB / Fastboot / Samsung Download) con descarga portatil de platform-tools.
2. Ficha tecnica en vivo, salud real de bateria (dumpsys battery), reinicios rapidos, capturas y consola ADB.
3. Sincronizacion con Supabase (Login TallerFix, listado de ordenes y creacion desde equipo conectado).
4. Asistente Tecnico con Ollama Local (http://localhost:11434) y respaldo offline.
"""

from __future__ import annotations

import datetime as dt
import io
import json
import os
import random
import re
import shlex
import shutil
import string
import subprocess
import sys
import threading
import time
import urllib.parse
import zipfile
from dataclasses import asdict, dataclass, field
from pathlib import Path
from typing import Any, Callable, Dict, List, Optional, Tuple

import requests

APP_NAME = "TallerFix PC"
APP_VERSION = "1.0.0"

DEFAULT_SUPABASE_URL = "https://cbhvchqjtqrlmvbcfbmh.supabase.co"
DEFAULT_TALLER_ID = "mi_taller"
DEFAULT_OLLAMA_URL = "http://localhost:11434"
DEFAULT_SCAN_INTERVAL_MS = 3500

TABLE_ORDENES = "ordenes"

PLATFORM_TOOLS_URLS = {
    "win32": "https://dl.google.com/android/repository/platform-tools-latest-windows.zip",
    "darwin": "https://dl.google.com/android/repository/platform-tools-latest-darwin.zip",
    "linux": "https://dl.google.com/android/repository/platform-tools-latest-linux.zip",
}

ORDER_STATUSES = [
    ("RECIBIDO", "Recibido"),
    ("EN_DIAGNOSTICO", "En diagnostico"),
    ("EN_REPARACION", "En reparacion"),
    ("LISTO_PARA_RETIRAR", "Listo para retirar"),
    ("ENTREGADO", "Entregado"),
]
STATUS_LABELS = dict(ORDER_STATUSES)

PAYMENT_STATUSES = [
    ("PENDIENTE", "Pendiente"),
    ("SENADO", "Senado"),
    ("PAGADO", "Pagado"),
]

# Catalogo rapido para traducir codigos tecnicos frecuentes en talleres de LATAM
COMMERCIAL_MODEL_MAP = {
    "SM-A035M": "Samsung Galaxy A03",
    "SM-A045M": "Samsung Galaxy A04",
    "SM-A047M": "Samsung Galaxy A04s",
    "SM-A055M": "Samsung Galaxy A05",
    "SM-A057M": "Samsung Galaxy A05s",
    "SM-A125M": "Samsung Galaxy A12",
    "SM-A135M": "Samsung Galaxy A13",
    "SM-A145M": "Samsung Galaxy A14 (4G)",
    "SM-A146M": "Samsung Galaxy A14 (5G)",
    "SM-A155M": "Samsung Galaxy A15 (4G)",
    "SM-A156M": "Samsung Galaxy A15 (5G)",
    "SM-A225M": "Samsung Galaxy A22 (4G)",
    "SM-A235M": "Samsung Galaxy A23 (4G)",
    "SM-A245M": "Samsung Galaxy A24",
    "SM-A256E": "Samsung Galaxy A25 (5G)",
    "SM-A325M": "Samsung Galaxy A32 (4G)",
    "SM-A336M": "Samsung Galaxy A33 (5G)",
    "SM-A346M": "Samsung Galaxy A34 (5G)",
    "SM-A356E": "Samsung Galaxy A35 (5G)",
    "SM-A366E": "Samsung Galaxy A36 (5G)",
    "SM-A525M": "Samsung Galaxy A52",
    "SM-A528B": "Samsung Galaxy A52s (5G)",
    "SM-A536E": "Samsung Galaxy A53 (5G)",
    "SM-A546E": "Samsung Galaxy A54 (5G)",
    "SM-A556E": "Samsung Galaxy A55 (5G)",
    "SM-A566E": "Samsung Galaxy A56 (5G)",
    "SM-G991B": "Samsung Galaxy S21",
    "SM-S711B": "Samsung Galaxy S23 FE",
    "SM-S911B": "Samsung Galaxy S23",
    "SM-S918B": "Samsung Galaxy S23 Ultra",
    "SM-S921B": "Samsung Galaxy S24",
    "SM-S928B": "Samsung Galaxy S24 Ultra",
    "XT2053": "Moto E6s",
    "XT2127": "Moto G20 / G10",
    "XT2163": "Moto G Pure / E",
    "XT2173": "Moto G31",
    "XT2221": "Moto G52",
    "XT2235": "Moto G32",
    "XT2335": "Moto G13 / G23",
    "XT2343": "Moto G54 (5G)",
    "XT2417": "Moto G24 / G24 Power",
    "M2006C3LG": "Redmi 9A",
    "21061119AG": "Redmi 10",
    "2201117TG": "Redmi Note 11 (4G)",
    "22120RN86G": "Redmi 12C",
    "23021RAA2Y": "Redmi Note 12 (4G)",
    "23129RAA4G": "Redmi Note 13 (4G)",
}

BATTERY_STATUS_ES = {
    "1": "Desconocido",
    "2": "Cargando",
    "3": "Descargando",
    "4": "Sin cargar",
    "5": "Completa (100%)",
}

BATTERY_HEALTH_ES = {
    "1": "Desconocida",
    "2": "Buena",
    "3": "Sobrecalentamiento",
    "4": "Danada / Agotada",
    "5": "Sobretension",
    "6": "Falla no especificada",
    "7": "Temperatura baja (Fria)",
}

WORKSHOP_AI_SYSTEM_PROMPT = (
    "Eres un tecnico maestro especialista en reparacion de celulares (hardware, microsoldadura, "
    "lineas VBAT/VCC_MAIN, PMIC, carga, backlight, humedad y software Android/iOS). "
    "Responde siempre en espanol claro, tecnico y estructurado por pasos de medicion y precaucion."
)

WHATSAPP_QUOTE_SYSTEM_PROMPT = (
    "Eres el encargado de atencion al cliente de un taller de reparacion de celulares llamado TallerFix. "
    "Redacta un unico mensaje profesional, cordial y breve listo para enviar por WhatsApp en espanol. "
    "Incluye equipo, reparacion, precio, demora y garantia sin inventar datos faltantes."
)

QUICK_DIAGNOSTIC_PROMPTS = [
    (
        "Corto en VBAT",
        "Tengo un equipo con consumo inicial o corto en linea VBAT. Que pasos y mediciones debo hacer con multimetro y fuente regulada?",
    ),
    (
        "Mojado sin backlight",
        "Equipo mojado que enciende pero queda sin luz de pantalla (backlight). Que bobina, diodo y lineas debo medir?",
    ),
    (
        "No carga (0.00A)",
        "Conecto el cargador y marca 0.00A en tester USB. Como diferencio pin de carga, flex main, OVP o IC de carga?",
    ),
    (
        "Modos Download/EDL/DFU",
        "Resumen rapido de como ingresar en modo Download (Samsung), EDL 9008 (Qualcomm) y DFU (iPhone).",
    ),
]


def get_app_base_dir() -> Path:
    """Devuelve la carpeta real junto al ejecutable (compatible con PyInstaller --onefile)."""
    if getattr(sys, "frozen", False):
        return Path(sys.executable).resolve().parent
    return Path(__file__).resolve().parent


BASE_DIR = get_app_base_dir()
CONFIG_FILE = BASE_DIR / "config.json"
PLATFORM_TOOLS_DIR = BASE_DIR / "platform-tools"
SCREENSHOTS_DIR = BASE_DIR / "capturas"


def get_subprocess_flags() -> int:
    """Oculta la ventana CMD negra al ejecutar adb/fastboot desde la app GUI en Windows."""
    if sys.platform == "win32":
        return getattr(subprocess, "CREATE_NO_WINDOW", 0x08000000)
    return 0


def now_millis() -> int:
    return int(time.time() * 1000)


def generate_order_code() -> str:
    chars = string.ascii_uppercase + string.digits
    suffix = "".join(random.choices(chars, k=4))
    return f"ORD-{suffix}"


def normalize_url(raw_url: str, default_url: str) -> str:
    clean = (raw_url or "").strip().rstrip("/")
    if not clean:
        return default_url
    if not re.match(r"^https?://", clean, re.IGNORECASE):
        clean = f"http://{clean}"
    return clean


def resolve_commercial_model(brand: str, tech_code: str, market_name: str = "") -> str:
    clean_market = (market_name or "").strip()
    clean_code = (tech_code or "").strip().upper()
    clean_brand = (brand or "").strip().capitalize()

    if clean_market and clean_market.upper() != clean_code:
        if clean_brand and clean_brand.lower() not in clean_market.lower():
            return f"{clean_brand} {clean_market}"
        return clean_market

    if clean_code in COMMERCIAL_MODEL_MAP:
        return COMMERCIAL_MODEL_MAP[clean_code]

    # Coincidencia por prefijo (ej. XT2235-2 -> XT2235)
    base_code = clean_code.split("-", 1)[0]
    if base_code in COMMERCIAL_MODEL_MAP:
        return COMMERCIAL_MODEL_MAP[base_code]

    # Busqueda parcial de modelos SM-/XT
    for key, label in COMMERCIAL_MODEL_MAP.items():
        if key and clean_code.startswith(key):
            return label

    if clean_brand and clean_code:
        return f"{clean_brand} {tech_code.strip()}"
    return tech_code.strip() or clean_brand or "Equipo Android"


def parse_dumpsys_battery(raw_output: str) -> Dict[str, Any]:
    """Parsea la salida real de 'adb shell dumpsys battery' en un diccionario legible."""
    info: Dict[str, Any] = {
        "level": None,
        "scale": 100,
        "percent": None,
        "voltage_mv": None,
        "voltage_v": None,
        "temperature_c": None,
        "status_code": "",
        "status_label": "Desconocido",
        "health_code": "",
        "health_label": "Desconocida",
        "charging_source": "Sin cargador",
        "technology": "",
    }
    if not raw_output:
        return info

    sources: List[str] = []
    for line in raw_output.splitlines():
        if ":" not in line:
            continue
        k, v = line.split(":", 1)
        key = k.strip().lower()
        val = v.strip()

        if key == "level" and val.lstrip("-").isdigit():
            info["level"] = int(val)
        elif key == "scale" and val.lstrip("-").isdigit():
            scale_val = int(val)
            info["scale"] = scale_val if scale_val > 0 else 100
        elif key == "voltage" and val.lstrip("-").isdigit():
            mv = int(val)
            info["voltage_mv"] = mv
            info["voltage_v"] = round(mv / 1000.0, 2) if mv >= 100 else round(float(mv), 2)
        elif key == "temperature" and val.lstrip("-").isdigit():
            info["temperature_c"] = round(int(val) / 10.0, 1)
        elif key == "status":
            info["status_code"] = val
            info["status_label"] = BATTERY_STATUS_ES.get(val, f"Estado {val}")
        elif key == "health":
            info["health_code"] = val
            info["health_label"] = BATTERY_HEALTH_ES.get(val, f"Salud {val}")
        elif key == "technology":
            info["technology"] = val
        elif key == "ac powered" and val.lower() == "true":
            sources.append("AC")
        elif key == "usb powered" and val.lower() == "true":
            sources.append("USB")
        elif key == "wireless powered" and val.lower() == "true":
            sources.append("Inalambrica")

    if info["level"] is not None:
        info["percent"] = max(0, min(100, round((info["level"] * 100.0) / info["scale"])))
    if sources:
        info["charging_source"] = " + ".join(sources)
    return info


def parse_adb_devices_output(raw_output: str) -> List[Dict[str, str]]:
    """Parsea 'adb devices -l' devolviendo lista de equipos con serial, estado y metadata."""
    devices: List[Dict[str, str]] = []
    if not raw_output:
        return devices

    for line in raw_output.splitlines():
        s = line.strip()
        if not s or s.startswith("List of devices") or s.startswith("* daemon"):
            continue
        parts = s.split()
        if len(parts) < 2:
            continue
        serial = parts[0]
        state = parts[1].lower()
        extras: Dict[str, str] = {}
        for token in parts[2:]:
            if ":" in token:
                ek, ev = token.split(":", 1)
                extras[ek.strip().lower()] = ev.strip()
        devices.append(
            {
                "serial": serial,
                "mode": "adb",
                "state": state,
                "model_hint": extras.get("model", "").replace("_", " "),
                "product_hint": extras.get("product", ""),
                "device_hint": extras.get("device", ""),
            }
        )
    return devices


def parse_fastboot_devices_output(raw_output: str) -> List[Dict[str, str]]:
    """Parsea 'fastboot devices'."""
    devices: List[Dict[str, str]] = []
    if not raw_output:
        return devices
    for line in raw_output.splitlines():
        s = line.strip()
        if not s:
            continue
        parts = s.split()
        if len(parts) >= 2 and parts[1].lower() == "fastboot":
            devices.append(
                {
                    "serial": parts[0],
                    "mode": "fastboot",
                    "state": "fastboot",
                    "model_hint": "Modo Fastboot / Bootloader",
                    "product_hint": "",
                    "device_hint": "",
                }
            )
    return devices


def parse_samsung_download_pnp(raw_output: str) -> List[Dict[str, str]]:
    """Detecta equipos Samsung en modo Download/Odin (VID_04E8) desde salida JSON/texto de PowerShell."""
    devices: List[Dict[str, str]] = []
    text = (raw_output or "").strip()
    if not text:
        return devices

    try:
        parsed = json.loads(text)
        rows = parsed if isinstance(parsed, list) else [parsed]
        seen = set()
        for row in rows:
            if not isinstance(row, dict):
                continue
            name = str(row.get("FriendlyName") or "").strip()
            instance_id = str(row.get("InstanceId") or "").strip()
            haystack = f"{name} {instance_id}".lower()
            if "04e8" not in haystack and "samsung" not in haystack:
                continue
            if any(kw in haystack for kw in ("download", "modem", "odin", "composite", "adb")):
                key = instance_id or name
                if key in seen:
                    continue
                seen.add(key)
                label = name or "Samsung USB / Modem"
                state = "download" if ("modem" in haystack or "download" in haystack or "odin" in haystack) else "samsung_usb"
                devices.append(
                    {
                        "serial": instance_id.split("\\")[-1] if instance_id else "SAMSUNG-USB",
                        "mode": "samsung",
                        "state": state,
                        "model_hint": label,
                        "product_hint": "Samsung",
                        "device_hint": "",
                    }
                )
    except (json.JSONDecodeError, TypeError):
        pass
    return devices


@dataclass
class ConnectedDeviceInfo:
    serial: str
    mode: str  # "adb" | "fastboot" | "samsung"
    state: str  # "device" | "unauthorized" | "offline" | "recovery" | "fastboot" | "download"
    brand: str = ""
    model_code: str = ""
    commercial_name: str = ""
    android_version: str = ""
    sdk_level: str = ""
    security_patch: str = ""
    bootloader_status: str = "Desconocido"
    root_status: str = "Desconocido"
    battery: Dict[str, Any] = field(default_factory=dict)

    @property
    def display_title(self) -> str:
        name = self.commercial_name or self.model_code or self.serial
        return f"{name} ({self.state.upper()})"

    def format_device_model_for_order(self) -> str:
        parts: List[str] = []
        if self.commercial_name:
            parts.append(self.commercial_name)
        elif self.brand or self.model_code:
            parts.append(f"{self.brand} {self.model_code}".strip())
        if self.model_code and self.model_code not in " ".join(parts):
            parts.append(f"({self.model_code})")
        return " ".join(parts).strip() or f"Equipo {self.serial}"

    def format_technical_notes_for_order(self) -> str:
        lines = [
            f"[TallerFix PC · Deteccion USB ({dt.datetime.now().strftime('%d/%m/%Y %H:%M')})]",
            f"- Marca: {self.brand or 'No disponible'}",
            f"- Modelo comercial: {self.commercial_name or 'No disponible'}",
            f"- Codigo tecnico (ro.product.model): {self.model_code or 'No disponible'}",
            f"- Serial: {self.serial}",
            f"- Modo / Estado USB: {self.mode.upper()} / {self.state}",
        ]
        if self.android_version:
            extra_sdk = f" (SDK {self.sdk_level})" if self.sdk_level else ""
            lines.append(f"- Android: {self.android_version}{extra_sdk}")
        if self.security_patch:
            lines.append(f"- Parche seguridad: {self.security_patch}")
        lines.append(f"- Bootloader: {self.bootloader_status}")
        lines.append(f"- Root: {self.root_status}")
        bat = self.battery or {}
        if bat.get("percent") is not None or bat.get("voltage_mv") is not None:
            pct = f"{bat['percent']}%" if bat.get("percent") is not None else "N/D"
            volt = f"{bat['voltage_mv']} mV ({bat['voltage_v']} V)" if bat.get("voltage_mv") is not None else "N/D"
            temp = f"{bat['temperature_c']} °C" if bat.get("temperature_c") is not None else "N/D"
            lines.append(
                f"- Bateria real: {pct} · Salud: {bat.get('health_label', 'N/D')} · "
                f"Estado: {bat.get('status_label', 'N/D')} · Voltaje: {volt} · Temp: {temp}"
            )
        return "\n".join(lines)


def build_order_payload_from_device(
    device: Optional[ConnectedDeviceInfo],
    taller_id: str,
    user_id: Optional[str],
    client_name: str,
    client_phone: str,
    reported_issue: str,
    estimated_budget: float = 0.0,
    internal_part_cost: float = 0.0,
    device_model_override: str = "",
    order_code: Optional[str] = None,
    status: str = "RECIBIDO",
    payment_status: str = "PENDIENTE",
    extra_notes: str = "",
) -> Dict[str, Any]:
    """Construye el payload JSON exacto compatible con la tabla 'ordenes' de Supabase."""
    clean_taller = (taller_id or DEFAULT_TALLER_ID).strip() or DEFAULT_TALLER_ID
    clean_code = (order_code or generate_order_code()).strip().upper()
    ts = now_millis()
    delivery_ts = ts + (48 * 3600 * 1000)

    resolved_model = (device_model_override or "").strip()
    if not resolved_model and device is not None:
        resolved_model = device.format_device_model_for_order()

    tech_notes = device.format_technical_notes_for_order() if device is not None else ""
    clean_extra = (extra_notes or "").strip()
    combined_notes = "\n\n".join(p for p in (clean_extra, tech_notes) if p)

    reception_check = {
        "screen": "SIN_PROBAR",
        "touch": "SIN_PROBAR",
        "charge": "SIN_PROBAR",
        "cameras": "SIN_PROBAR",
        "speaker": "SIN_PROBAR",
        "microphone": "SIN_PROBAR",
        "wifi_signal": "SIN_PROBAR",
        "buttons": "SIN_PROBAR",
    }

    payload: Dict[str, Any] = {
        "id": f"{clean_taller}__{clean_code}",
        "taller_id": clean_taller,
        "order_code": clean_code,
        "created_at_millis": ts,
        "updated_at_millis": ts,
        "delivered_at_millis": None,
        "client_name": client_name.strip(),
        "client_phone": client_phone.strip(),
        "device_model": resolved_model or "Equipo Android",
        "reported_issue": reported_issue.strip() or "Revision tecnica por USB",
        "estimated_delivery_millis": delivery_ts,
        "estimated_budget": max(0.0, float(estimated_budget or 0.0)),
        "internal_part_cost": max(0.0, float(internal_part_cost or 0.0)),
        "status": status,
        "repair_notes": combined_notes,
        "unlock_pin": "",
        "unlock_pattern": [],
        "reception_check": reception_check,
        "used_spare_part_name": "",
        "labels": [],
        "payment_status": payment_status,
        "advance_payment_amount": 0.0,
        "eliminado": False,
        "user_id": (user_id or "").strip() or None,
    }
    return payload


def build_offline_diagnostic_reply(device: Optional[ConnectedDeviceInfo], question: str) -> str:
    ctx = (question or "").lower()
    header = (
        f"Guia rapida para {device.format_device_model_for_order()}"
        if device is not None
        else "Guia tecnica de taller (Modo Offline)"
    )
    if "vbat" in ctx or "corto" in ctx or "consumo" in ctx:
        return (
            f"{header}\n"
            "1) Desconecta bateria y flex secundarios; mide caida de tension (escala diodo) en el conector FPC de bateria.\n"
            "2) Inyecta 3.8V-4.0V con fuente limitada a 1.5A en VBAT; usa alcohol isopropilico/rosin o camara termica cerca del PMIC y RF.\n"
            "3) Si solo consume al dar Power (80-150mA fijo), revisa lineas secundarias LDO, reloj o bus I2C."
        )
    if "mojad" in ctx or "agua" in ctx or "backlight" in ctx:
        return (
            f"{header}\n"
            "1) No conectes cargador ni bateria hasta limpiar placa con alcohol isopropilico o ultrasonido.\n"
            "2) En falla de backlight: inspecciona pines del FPC display, bobina elevadora, diodo Schottky y capacitor de salida (~15V-24V).\n"
            "3) Revisa tambien OVP y zona de carga por sulfatacion."
        )
    if "carga" in ctx or "0.00" in ctx or "pin" in ctx or "usb" in ctx:
        return (
            f"{header}\n"
            "1) Mide con tester USB si pasa de 0.00A a 0.45A-1.8A y verifica 5V en VBUS sobre la subplaca.\n"
            "2) Mide caida de tension en D+, D- y CC1/CC2 respecto a masa para descartar flex main o pin danado.\n"
            "3) Prueba una bateria con >3.8V antes de intervenir el IC de carga o PMIC."
        )
    if "download" in ctx or "edl" in ctx or "dfu" in ctx:
        return (
            f"{header}\n"
            "1) Samsung (Download): apaga, manten Vol+ y Vol- y conecta USB a la PC.\n"
            "2) Qualcomm (EDL 9008): adb reboot edl o test points dedicados sin bateria.\n"
            "3) iPhone (DFU en iPhone 8+): Vol+ rapido, Vol- rapido, Power hasta negro, luego Power+Vol- 5s, suelta Power y sostene Vol- 10s."
        )
    return (
        f"{header}\n"
        "1) Registra consumo en fuente regulada (en reposo y al dar pulso de Power).\n"
        "2) Desconecta camaras, subplaca y display para aislar periféricos en corto.\n"
        "3) Inicia Ollama en esta PC ('ollama serve' + 'ollama pull qwen2.5:3b') para respuestas IA completas sin internet."
    )


def build_fallback_whatsapp_quote(
    client_name: str,
    device_model: str,
    repair_summary: str,
    price_text: str,
    delay_text: str = "24 a 48 hs",
    warranty_text: str = "30 dias",
) -> str:
    clean_client = (client_name or "").strip()
    greeting = f"Hola {clean_client}!" if clean_client else "Hola!"
    clean_device = (device_model or "").strip() or "tu equipo"
    clean_repair = (repair_summary or "").strip() or "revision y reparacion tecnica"
    clean_price = (price_text or "").strip() or "A confirmar"
    if clean_price != "A confirmar" and not clean_price.startswith("$") and clean_price.replace(".", "").replace(",", "").isdigit():
        clean_price = f"${clean_price}"
    return (
        f"{greeting} Te saludamos de *TallerFix*.\n\n"
        f"Te pasamos el presupuesto para *{clean_device}*:\n"
        f"- Trabajo: {clean_repair}\n"
        f"- Valor estimado: {clean_price}\n"
        f"- Demora aproximada: {(delay_text or '24 a 48 hs').strip()}\n"
        f"- Garantia: {(warranty_text or '30 dias').strip()} sobre el trabajo realizado.\n\n"
        "Confirmas el presupuesto asi avanzamos con la reparacion? Muchas gracias!"
    )


# ==================== Configuracion local ====================
@dataclass
class AppConfig:
    supabase_url: str = DEFAULT_SUPABASE_URL
    supabase_anon_key: str = ""
    taller_id: str = DEFAULT_TALLER_ID
    ollama_url: str = DEFAULT_OLLAMA_URL
    ollama_model: str = ""
    appearance_mode: str = "dark"
    user_id: str = ""
    user_email: str = ""
    access_token: str = ""
    refresh_token: str = ""

    @classmethod
    def load(cls, path: Path = CONFIG_FILE) -> "AppConfig":
        env_anon = os.getenv("SUPABASE_ANON_KEY", "").strip()
        if not path.exists():
            return cls(supabase_anon_key=env_anon)
        try:
            raw = json.loads(path.read_text(encoding="utf-8"))
            return cls(
                supabase_url=normalize_url(str(raw.get("supabase_url", DEFAULT_SUPABASE_URL)), DEFAULT_SUPABASE_URL),
                supabase_anon_key=str(raw.get("supabase_anon_key", "")).strip() or env_anon,
                taller_id=str(raw.get("taller_id", DEFAULT_TALLER_ID)).strip() or DEFAULT_TALLER_ID,
                ollama_url=normalize_url(str(raw.get("ollama_url", DEFAULT_OLLAMA_URL)), DEFAULT_OLLAMA_URL),
                ollama_model=str(raw.get("ollama_model", "")).strip(),
                appearance_mode="light" if str(raw.get("appearance_mode", "dark")).lower() == "light" else "dark",
                user_id=str(raw.get("user_id", "")).strip(),
                user_email=str(raw.get("user_email", "")).strip(),
                access_token=str(raw.get("access_token", "")).strip(),
                refresh_token=str(raw.get("refresh_token", "")).strip(),
            )
        except Exception:
            return cls(supabase_anon_key=env_anon)

    def save(self, path: Path = CONFIG_FILE) -> None:
        path.write_text(json.dumps(asdict(self), indent=2, ensure_ascii=False), encoding="utf-8")


# ==================== Cliente Supabase REST ====================
class SupabaseClient:
    """
    Cliente REST para TallerFix Supabase.
    Regla obligatoria: En todas las consultas /rest/v1/... envia SIEMPRE la
    SUPABASE_ANON_KEY fija tanto en 'apikey' como en 'Authorization: Bearer <SUPABASE_ANON_KEY>'.
    """

    def __init__(self, session: Optional[requests.Session] = None):
        self.session = session or requests.Session()

    def _validate(self, url: str, anon_key: str) -> Tuple[str, str]:
        clean_url = normalize_url(url, DEFAULT_SUPABASE_URL)
        clean_key = (anon_key or "").strip()
        if not clean_key:
            raise ValueError("Falta la SUPABASE_ANON_KEY (sb_publishable_...). Configurala en la pestana Supabase / Ajustes.")
        return clean_url, clean_key

    def _rest_headers(self, anon_key: str, extra: Optional[Dict[str, str]] = None) -> Dict[str, str]:
        headers = {
            "apikey": anon_key,
            "Authorization": f"Bearer {anon_key}",
            "Accept": "application/json",
            "Content-Type": "application/json",
        }
        if extra:
            headers.update(extra)
        return headers

    def sign_in(self, supabase_url: str, anon_key: str, email: str, password: str) -> Dict[str, Any]:
        clean_url, clean_key = self._validate(supabase_url, anon_key)
        clean_email = (email or "").strip()
        if not clean_email or not password:
            raise ValueError("Ingresa tu email y contrasena.")
        endpoint = f"{clean_url}/auth/v1/token?grant_type=password"
        resp = self.session.post(
            endpoint,
            headers={"apikey": clean_key, "Content-Type": "application/json", "Accept": "application/json"},
            json={"email": clean_email, "password": password},
            timeout=15,
        )
        data = self._safe_json(resp)
        if not resp.ok:
            msg = data.get("error_description") or data.get("msg") or data.get("message") or f"HTTP {resp.status_code}"
            raise RuntimeError(f"Error al iniciar sesion: {msg}")
        user = data.get("user") or {}
        uid = str(user.get("id") or data.get("id") or "").strip()
        if not uid:
            raise RuntimeError("Supabase Auth no devolvio user_id.")
        return {
            "user_id": uid,
            "email": str(user.get("email") or clean_email),
            "access_token": str(data.get("access_token") or ""),
            "refresh_token": str(data.get("refresh_token") or ""),
        }

    def fetch_orders(self, supabase_url: str, anon_key: str, taller_id: str, user_id: str = "") -> List[Dict[str, Any]]:
        clean_url, clean_key = self._validate(supabase_url, anon_key)
        clean_taller = urllib.parse.quote((taller_id or DEFAULT_TALLER_ID).strip() or DEFAULT_TALLER_ID, safe="")
        clean_uid = (user_id or "").strip()
        headers = self._rest_headers(clean_key)

        if clean_uid:
            encoded_uid = urllib.parse.quote(clean_uid, safe="")
            primary_url = (
                f"{clean_url}/rest/v1/{TABLE_ORDENES}"
                f"?or=(user_id.eq.{encoded_uid},taller_id.eq.{clean_taller})&select=*&order=updated_at_millis.desc"
            )
        else:
            primary_url = (
                f"{clean_url}/rest/v1/{TABLE_ORDENES}"
                f"?taller_id=eq.{clean_taller}&select=*&order=updated_at_millis.desc"
            )
        fallback_url = (
            f"{clean_url}/rest/v1/{TABLE_ORDENES}"
            f"?taller_id=eq.{clean_taller}&select=*&order=updated_at_millis.desc"
        )

        resp = self.session.get(primary_url, headers=headers, timeout=20)
        if not resp.ok and clean_uid and resp.status_code in (400, 404) and "user_id" in resp.text.lower():
            resp = self.session.get(fallback_url, headers=headers, timeout=20)

        if not resp.ok:
            raise RuntimeError(f"Error al leer ordenes (HTTP {resp.status_code}): {resp.text[:220]}")
        rows = self._safe_json(resp)
        if not isinstance(rows, list):
            return []
        return [r for r in rows if isinstance(r, dict) and not r.get("eliminado", False)]

    def upsert_order(self, supabase_url: str, anon_key: str, order_payload: Dict[str, Any]) -> Dict[str, Any]:
        clean_url, clean_key = self._validate(supabase_url, anon_key)
        endpoint = f"{clean_url}/rest/v1/{TABLE_ORDENES}"
        headers = self._rest_headers(
            clean_key,
            extra={"Prefer": "resolution=merge-duplicates,return=representation"},
        )

        body_item = dict(order_payload)
        resp = self.session.post(endpoint, headers=headers, json=[body_item], timeout=20)

        # Compatibilidad con esquemas que aun no tengan user_id o firma_base64
        for _ in range(2):
            if resp.status_code == 400:
                lower = resp.text.lower()
                changed = False
                if "user_id" in lower and "user_id" in body_item:
                    body_item.pop("user_id", None)
                    changed = True
                if "firma_base64" in lower and "firma_base64" in body_item:
                    body_item.pop("firma_base64", None)
                    changed = True
                if not changed:
                    break
                resp = self.session.post(endpoint, headers=headers, json=[body_item], timeout=20)
            else:
                break

        if not resp.ok:
            raise RuntimeError(f"Error al guardar orden (HTTP {resp.status_code}): {resp.text[:240]}")
        data = self._safe_json(resp)
        if isinstance(data, list) and data:
            return data[0]
        return body_item

    @staticmethod
    def _safe_json(resp: requests.Response) -> Any:
        try:
            return resp.json()
        except Exception:
            return {}


# ==================== Cliente Ollama Local ====================
class OllamaClient:
    def __init__(self, session: Optional[requests.Session] = None):
        self.session = session or requests.Session()

    def fetch_models(self, base_url: str) -> List[str]:
        clean_url = normalize_url(base_url, DEFAULT_OLLAMA_URL)
        resp = self.session.get(f"{clean_url}/api/tags", timeout=6)
        if not resp.ok:
            raise RuntimeError(f"Ollama respondio HTTP {resp.status_code}")
        data = resp.json() or {}
        models = data.get("models") or []
        names: List[str] = []
        for item in models:
            if isinstance(item, dict):
                n = str(item.get("name") or item.get("model") or "").strip()
                if n and n not in names:
                    names.append(n)
        return names

    def generate_chat(
        self,
        base_url: str,
        model: str,
        system_prompt: str,
        user_prompt: str,
        history: Optional[List[Tuple[str, str]]] = None,
    ) -> str:
        clean_url = normalize_url(base_url, DEFAULT_OLLAMA_URL)
        clean_model = (model or "").strip()
        if not clean_model:
            raise ValueError("Selecciona un modelo de Ollama instalado (ej. qwen2.5:3b o llama3.2).")

        messages = [{"role": "system", "content": system_prompt}]
        for role, text in (history or [])[-6:]:
            messages.append({"role": role, "content": text})
        messages.append({"role": "user", "content": user_prompt})

        chat_resp = self.session.post(
            f"{clean_url}/api/chat",
            json={"model": clean_model, "messages": messages, "stream": False},
            timeout=120,
        )
        if chat_resp.status_code == 404:
            gen_resp = self.session.post(
                f"{clean_url}/api/generate",
                json={"model": clean_model, "system": system_prompt, "prompt": user_prompt, "stream": False},
                timeout=120,
            )
            if not gen_resp.ok:
                raise RuntimeError(f"Ollama /api/generate HTTP {gen_resp.status_code}: {gen_resp.text[:160]}")
            gen_data = gen_resp.json() or {}
            text = str(gen_data.get("response") or "").strip()
            if not text:
                raise RuntimeError("Ollama devolvio una respuesta vacia.")
            return text

        if not chat_resp.ok:
            raise RuntimeError(f"Ollama /api/chat HTTP {chat_resp.status_code}: {chat_resp.text[:160]}")
        data = chat_resp.json() or {}
        reply = str((data.get("message") or {}).get("content") or data.get("response") or "").strip()
        if not reply:
            raise RuntimeError("Ollama devolvio una respuesta vacia.")
        return reply


# ==================== Gestor USB (ADB / Fastboot / Samsung) ====================
class UsbDeviceManager:
    def __init__(self, tools_dir: Path = PLATFORM_TOOLS_DIR):
        self.tools_dir = tools_dir

    def _exe_name(self, base: str) -> str:
        return f"{base}.exe" if sys.platform == "win32" else base

    def resolve_adb(self) -> Optional[str]:
        local = self.tools_dir / self._exe_name("adb")
        if local.is_file():
            return str(local)
        return shutil.which("adb")

    def resolve_fastboot(self) -> Optional[str]:
        local = self.tools_dir / self._exe_name("fastboot")
        if local.is_file():
            return str(local)
        return shutil.which("fastboot")

    def download_platform_tools(
        self,
        progress_cb: Optional[Callable[[float, str], None]] = None,
    ) -> Path:
        url = PLATFORM_TOOLS_URLS.get(sys.platform, PLATFORM_TOOLS_URLS["win32"])
        if progress_cb:
            progress_cb(0.05, "Descargando platform-tools oficial de Google...")

        resp = requests.get(url, stream=True, timeout=60)
        resp.raise_for_status()
        total = int(resp.headers.get("Content-Length") or 0)
        buf = io.BytesIO()
        downloaded = 0
        for chunk in resp.iter_content(chunk_size=128 * 1024):
            if not chunk:
                continue
            buf.write(chunk)
            downloaded += len(chunk)
            if progress_cb and total > 0:
                pct = min(0.85, (downloaded / total) * 0.85)
                mb = downloaded / (1024 * 1024)
                total_mb = total / (1024 * 1024)
                progress_cb(pct, f"Descargando: {mb:.1f} / {total_mb:.1f} MB")

        if progress_cb:
            progress_cb(0.88, "Extrayendo adb y fastboot portatiles...")

        buf.seek(0)
        self.tools_dir.mkdir(parents=True, exist_ok=True)
        resolved_root = self.tools_dir.resolve()

        with zipfile.ZipFile(buf) as zf:
            for member in zf.infolist():
                name = member.filename.replace("\\", "/")
                if name.startswith("platform-tools/"):
                    rel = name[len("platform-tools/") :]
                else:
                    rel = name
                if not rel or rel.endswith("/"):
                    continue
                target_path = (resolved_root / rel).resolve()
                # Proteccion Zip-Slip
                if not str(target_path).startswith(str(resolved_root)):
                    continue
                target_path.parent.mkdir(parents=True, exist_ok=True)
                with zf.open(member) as src, open(target_path, "wb") as dst:
                    shutil.copyfileobj(src, dst)
                if sys.platform != "win32" and target_path.name in ("adb", "fastboot"):
                    os.chmod(target_path, 0o755)

        if progress_cb:
            progress_cb(1.0, "platform-tools portatiles listos!")
        return self.tools_dir

    def run_cmd(self, args: List[str], timeout: int = 12) -> Tuple[int, str, str]:
        try:
            proc = subprocess.run(
                args,
                capture_output=True,
                text=True,
                encoding="utf-8",
                errors="replace",
                timeout=timeout,
                shell=False,
                creationflags=get_subprocess_flags(),
            )
            return proc.returncode, proc.stdout or "", proc.stderr or ""
        except FileNotFoundError:
            return -1, "", f"No se encontro el ejecutable: {args[0]}"
        except subprocess.TimeoutExpired:
            return -2, "", "Tiempo de espera agotado al comunicarse con el equipo."
        except Exception as exc:
            return -3, "", str(exc)

    def scan_devices(self) -> List[ConnectedDeviceInfo]:
        results: List[ConnectedDeviceInfo] = []
        seen_serials = set()

        adb = self.resolve_adb()
        if adb:
            code, out, _ = self.run_cmd([adb, "devices", "-l"], timeout=8)
            if code == 0:
                for entry in parse_adb_devices_output(out):
                    serial = entry["serial"]
                    seen_serials.add(serial)
                    info = ConnectedDeviceInfo(
                        serial=serial,
                        mode="adb",
                        state=entry["state"],
                        model_code=entry.get("model_hint", ""),
                        commercial_name=entry.get("model_hint", ""),
                    )
                    if entry["state"] in ("device", "recovery"):
                        self._populate_adb_details(adb, info)
                    results.append(info)

        fastboot = self.resolve_fastboot()
        if fastboot:
            code, out, _ = self.run_cmd([fastboot, "devices"], timeout=6)
            if code == 0:
                for entry in parse_fastboot_devices_output(out):
                    serial = entry["serial"]
                    if serial in seen_serials:
                        continue
                    seen_serials.add(serial)
                    info = ConnectedDeviceInfo(
                        serial=serial,
                        mode="fastboot",
                        state="fastboot",
                        commercial_name="Equipo en Fastboot / Bootloader",
                    )
                    self._populate_fastboot_details(fastboot, info)
                    results.append(info)

        if sys.platform == "win32":
            ps_script = (
                "Get-PnpDevice -PresentOnly -ErrorAction SilentlyContinue | "
                "Where-Object { $_.InstanceId -match 'VID_04E8' -or $_.FriendlyName -match 'SAMSUNG' } | "
                "Select-Object FriendlyName, InstanceId | ConvertTo-Json -Compress"
            )
            code, out, _ = self.run_cmd(
                ["powershell", "-NoProfile", "-Command", ps_script],
                timeout=6,
            )
            if code == 0 and out.strip():
                for entry in parse_samsung_download_pnp(out):
                    if entry["serial"] in seen_serials:
                        continue
                    if entry["state"] == "download":
                        results.append(
                            ConnectedDeviceInfo(
                                serial=entry["serial"],
                                mode="samsung",
                                state="download",
                                brand="Samsung",
                                commercial_name=entry["model_hint"] or "Samsung (Modo Download / Modem)",
                            )
                        )
        return results

    def _getprop(self, adb: str, serial: str, prop: str) -> str:
        code, out, _ = self.run_cmd([adb, "-s", serial, "shell", "getprop", prop], timeout=6)
        return out.strip() if code == 0 else ""

    def _populate_adb_details(self, adb: str, info: ConnectedDeviceInfo) -> None:
        serial = info.serial
        brand = self._getprop(adb, serial, "ro.product.manufacturer") or self._getprop(adb, serial, "ro.product.brand")
        model_code = self._getprop(adb, serial, "ro.product.model")
        market = (
            self._getprop(adb, serial, "ro.product.marketname")
            or self._getprop(adb, serial, "ro.config.marketing_name")
            or self._getprop(adb, serial, "ro.product.vendor.marketname")
        )
        android_ver = self._getprop(adb, serial, "ro.build.version.release")
        sdk_ver = self._getprop(adb, serial, "ro.build.version.sdk")
        patch = self._getprop(adb, serial, "ro.build.version.security_patch")
        hw_serial = self._getprop(adb, serial, "ro.serialno")

        locked = self._getprop(adb, serial, "ro.boot.flash.locked")
        verified = self._getprop(adb, serial, "ro.boot.verifiedbootstate").lower()
        vbmeta = self._getprop(adb, serial, "ro.boot.vbmeta.device_state").lower()
        if locked == "1" or (verified == "green" and vbmeta != "unlocked"):
            bl_status = "Bloqueado (Oficial)"
        elif locked == "0" or vbmeta == "unlocked" or verified == "orange":
            bl_status = "Desbloqueado"
        else:
            bl_status = "No reportado"

        _, su_out, _ = self.run_cmd(
            [adb, "-s", serial, "shell", "command -v su || ls /system/xbin/su /system/bin/su 2>/dev/null"],
            timeout=5,
        )
        root_status = "Detectado (su)" if "/su" in su_out else "No detectado"

        _, bat_out, _ = self.run_cmd([adb, "-s", serial, "shell", "dumpsys", "battery"], timeout=6)
        battery = parse_dumpsys_battery(bat_out)

        info.brand = brand.capitalize() if brand else ""
        info.model_code = model_code or info.model_code
        info.commercial_name = resolve_commercial_model(info.brand, info.model_code, market)
        if hw_serial and hw_serial != "unknown":
            info.serial = serial  # conservar serial USB para comandos -s
            if info.model_code and hw_serial != serial:
                info.brand = info.brand
        info.android_version = android_ver
        info.sdk_level = sdk_ver
        info.security_patch = patch
        info.bootloader_status = bl_status
        info.root_status = root_status
        info.battery = battery

    def _populate_fastboot_details(self, fastboot: str, info: ConnectedDeviceInfo) -> None:
        _, out, err = self.run_cmd([fastboot, "-s", info.serial, "getvar", "product"], timeout=5)
        combined = f"{out}\n{err}"
        m = re.search(r"product:\s*(\S+)", combined, re.IGNORECASE)
        if m:
            info.model_code = m.group(1)
            info.commercial_name = f"Fastboot ({info.model_code})"
        _, uout, uerr = self.run_cmd([fastboot, "-s", info.serial, "getvar", "unlocked"], timeout=5)
        ucomb = f"{uout}\n{uerr}".lower()
        if "unlocked: yes" in ucomb:
            info.bootloader_status = "Desbloqueado"
        elif "unlocked: no" in ucomb:
            info.bootloader_status = "Bloqueado (Oficial)"

    def reboot(self, device: ConnectedDeviceInfo, target: str) -> Tuple[bool, str]:
        """target: 'normal' | 'recovery' | 'bootloader' | 'download'"""
        if device.mode == "fastboot":
            fb = self.resolve_fastboot()
            if not fb:
                return False, "No se encontro fastboot. Descarga platform-tools portatiles."
            if target == "normal":
                args = [fb, "-s", device.serial, "reboot"]
            elif target == "bootloader":
                args = [fb, "-s", device.serial, "reboot-bootloader"]
            else:
                return False, f"En modo Fastboot solo estan disponibles Reboot Normal / Bootloader."
            code, out, err = self.run_cmd(args, timeout=10)
            return code == 0, (out or err or "Comando enviado.").strip()

        adb = self.resolve_adb()
        if not adb:
            return False, "No se encontro adb. Descarga platform-tools portatiles."
        if target == "normal":
            args = [adb, "-s", device.serial, "reboot"]
        elif target == "recovery":
            args = [adb, "-s", device.serial, "reboot", "recovery"]
        elif target == "bootloader":
            args = [adb, "-s", device.serial, "reboot", "bootloader"]
        elif target == "download":
            args = [adb, "-s", device.serial, "reboot", "download"]
        else:
            return False, f"Modo desconocido: {target}"
        code, out, err = self.run_cmd(args, timeout=10)
        return code == 0, (out or err or f"Reinicio a {target} enviado.").strip()

    def capture_screenshot(self, device: ConnectedDeviceInfo) -> Tuple[bool, str]:
        if device.mode != "adb":
            return False, "La captura de pantalla requiere un equipo conectado en modo ADB."
        adb = self.resolve_adb()
        if not adb:
            return False, "No se encontro adb. Descarga platform-tools portatiles."
        SCREENSHOTS_DIR.mkdir(parents=True, exist_ok=True)
        safe_serial = re.sub(r"[^A-Za-z0-9_-]", "_", device.serial)
        stamp = dt.datetime.now().strftime("%Y%m%d_%H%M%S")
        out_path = SCREENSHOTS_DIR / f"captura_{safe_serial}_{stamp}.png"
        try:
            proc = subprocess.run(
                [adb, "-s", device.serial, "exec-out", "screencap", "-p"],
                capture_output=True,
                timeout=20,
                shell=False,
                creationflags=get_subprocess_flags(),
            )
            if proc.returncode != 0 or not proc.stdout or len(proc.stdout) < 64:
                err_txt = (proc.stderr or b"").decode("utf-8", errors="replace").strip()
                return False, err_txt or "No se pudo capturar pantalla (verifica autorizacion USB)."
            out_path.write_bytes(proc.stdout)
            return True, str(out_path)
        except Exception as exc:
            return False, str(exc)

    def run_console_command(self, raw_cmd: str, selected_serial: str = "") -> str:
        clean = (raw_cmd or "").strip()
        if not clean:
            return ""
        try:
            tokens = shlex.split(clean, posix=(os.name != "nt"))
        except ValueError as exc:
            return f"[Error sintaxis] {exc}"
        if not tokens:
            return ""

        first = tokens[0].lower()
        if first in ("fastboot", "fastboot.exe"):
            fb = self.resolve_fastboot()
            if not fb:
                return "[Error] fastboot no disponible. Descarga platform-tools portatiles."
            cmd_args = [fb] + tokens[1:]
        else:
            adb = self.resolve_adb()
            if not adb:
                return "[Error] adb no disponible. Descarga platform-tools portatiles."
            rest = tokens[1:] if first in ("adb", "adb.exe") else tokens
            if selected_serial and rest and rest[0] not in ("devices", "version", "kill-server", "start-server", "-s"):
                cmd_args = [adb, "-s", selected_serial] + rest
            else:
                cmd_args = [adb] + rest

        code, out, err = self.run_cmd(cmd_args, timeout=30)
        parts = []
        if out.strip():
            parts.append(out.strip())
        if err.strip():
            parts.append(f"[stderr] {err.strip()}")
        if not parts:
            parts.append(f"(codigo {code})")
        return "\n".join(parts)


# ==================== Interfaz grafica CustomTkinter ====================
def launch_gui() -> None:
    import tkinter as tk
    from tkinter import messagebox
    import customtkinter as ctk

    ctk.set_default_color_theme("blue")

    class CreateOrderModal(ctk.CTkToplevel):
        def __init__(
            self,
            master: "TallerFixPCApp",
            device: Optional[ConnectedDeviceInfo],
            on_submit: Callable[[Dict[str, Any]], None],
        ):
            super().__init__(master)
            self.title("Crear Orden desde Equipo Conectado")
            self.geometry("560x650")
            self.minsize(480, 560)
            self.grab_set()
            self.device = device
            self.on_submit = on_submit

            wrap = ctk.CTkScrollableFrame(self, fg_color="transparent")
            wrap.pack(fill="both", expand=True, padx=18, pady=16)

            ctk.CTkLabel(
                wrap,
                text="Nueva Orden en Supabase",
                font=ctk.CTkFont(size=20, weight="bold"),
            ).pack(anchor="w")
            sub = (
                f"Autocompletado desde {device.format_device_model_for_order()} (serial {device.serial})"
                if device is not None
                else "Carga manual de orden de reparacion"
            )
            ctk.CTkLabel(wrap, text=sub, text_color=("gray35", "gray70")).pack(anchor="w", pady=(2, 12))

            self.code_var = tk.StringVar(value=generate_order_code())
            self.client_var = tk.StringVar()
            self.phone_var = tk.StringVar()
            self.model_var = tk.StringVar(
                value=device.format_device_model_for_order() if device is not None else ""
            )
            self.issue_var = tk.StringVar()
            self.budget_var = tk.StringVar(value="0")
            self.cost_var = tk.StringVar(value="0")
            self.status_var = tk.StringVar(value="RECIBIDO")
            self.pay_var = tk.StringVar(value="PENDIENTE")

            self._add_field(wrap, "Codigo de Orden:", self.code_var)
            self._add_field(wrap, "Nombre del Cliente *:", self.client_var)
            self._add_field(wrap, "WhatsApp / Telefono:", self.phone_var)
            self._add_field(wrap, "Equipo (Marca / Modelo / Codigo):", self.model_var)
            self._add_field(wrap, "Falla reportada *:", self.issue_var)

            row = ctk.CTkFrame(wrap, fg_color="transparent")
            row.pack(fill="x", pady=4)
            left = ctk.CTkFrame(row, fg_color="transparent")
            left.pack(side="left", fill="x", expand=True, padx=(0, 6))
            right = ctk.CTkFrame(row, fg_color="transparent")
            right.pack(side="left", fill="x", expand=True, padx=(6, 0))
            self._add_field(left, "Presupuesto ($):", self.budget_var)
            self._add_field(right, "Costo repuesto ($):", self.cost_var)

            row2 = ctk.CTkFrame(wrap, fg_color="transparent")
            row2.pack(fill="x", pady=6)
            ctk.CTkLabel(row2, text="Estado:").pack(side="left", padx=(0, 6))
            ctk.CTkOptionMenu(
                row2,
                values=[k for k, _ in ORDER_STATUSES],
                variable=self.status_var,
                width=165,
            ).pack(side="left", padx=(0, 12))
            ctk.CTkLabel(row2, text="Pago:").pack(side="left", padx=(0, 6))
            ctk.CTkOptionMenu(
                row2,
                values=[k for k, _ in PAYMENT_STATUSES],
                variable=self.pay_var,
                width=130,
            ).pack(side="left")

            ctk.CTkLabel(wrap, text="Ficha tecnica y salud de bateria (se guarda en notas):", font=ctk.CTkFont(weight="bold")).pack(
                anchor="w", pady=(10, 4)
            )
            self.notes_box = ctk.CTkTextbox(wrap, height=130)
            self.notes_box.pack(fill="x", pady=(0, 12))
            if device is not None:
                self.notes_box.insert("1.0", device.format_technical_notes_for_order())

            btns = ctk.CTkFrame(wrap, fg_color="transparent")
            btns.pack(fill="x", pady=(8, 4))
            ctk.CTkButton(btns, text="Cancelar", fg_color="gray45", hover_color="gray35", command=self.destroy).pack(
                side="left", expand=True, fill="x", padx=(0, 6)
            )
            ctk.CTkButton(
                btns,
                text="Guardar Orden en Supabase",
                fg_color="#10B981",
                hover_color="#059669",
                command=self._submit,
            ).pack(side="left", expand=True, fill="x", padx=(6, 0))

        def _add_field(self, parent: Any, label: str, var: tk.StringVar) -> None:
            ctk.CTkLabel(parent, text=label, font=ctk.CTkFont(size=12, weight="bold")).pack(anchor="w", pady=(6, 2))
            ctk.CTkEntry(parent, textvariable=var).pack(fill="x")

        def _submit(self) -> None:
            client_name = self.client_var.get().strip()
            issue = self.issue_var.get().strip()
            if not client_name:
                messagebox.showwarning("Campo requerido", "Ingresa el nombre del cliente.", parent=self)
                return
            if not issue:
                messagebox.showwarning("Campo requerido", "Describe la falla reportada.", parent=self)
                return
            try:
                budget = float(self.budget_var.get().replace(",", ".").strip() or 0.0)
            except ValueError:
                budget = 0.0
            try:
                cost = float(self.cost_var.get().replace(",", ".").strip() or 0.0)
            except ValueError:
                cost = 0.0

            app_cfg = self.master.cfg  # type: ignore[attr-defined]
            payload = build_order_payload_from_device(
                device=None,
                taller_id=app_cfg.taller_id,
                user_id=app_cfg.user_id,
                client_name=client_name,
                client_phone=self.phone_var.get(),
                reported_issue=issue,
                estimated_budget=budget,
                internal_part_cost=cost,
                device_model_override=self.model_var.get(),
                order_code=self.code_var.get(),
                status=self.status_var.get(),
                payment_status=self.pay_var.get(),
                extra_notes=self.notes_box.get("1.0", "end").strip(),
            )
            self.on_submit(payload)
            self.destroy()

    class TallerFixPCApp(ctk.CTk):
        def __init__(self):
            super().__init__()
            self.cfg = AppConfig.load()
            ctk.set_appearance_mode(self.cfg.appearance_mode)

            self.title(f"{APP_NAME} v{APP_VERSION} · TallerFix Escritorio Windows")
            self.geometry("1180x760")
            self.minsize(980, 650)

            self.usb = UsbDeviceManager()
            self.supabase = SupabaseClient()
            self.ollama = OllamaClient()

            self.devices: List[ConnectedDeviceInfo] = []
            self.selected_device: Optional[ConnectedDeviceInfo] = None
            self.orders: List[Dict[str, Any]] = []
            self.ollama_models: List[str] = []
            self.chat_history: List[Tuple[str, str]] = []
            self.scan_busy = False
            self.auto_scan_var = tk.BooleanVar(value=True)
            self.current_page = "usb"

            self.grid_columnconfigure(1, weight=1)
            self.grid_rowconfigure(0, weight=1)

            self._build_sidebar()
            self._build_pages()
            self._show_page("usb")
            self._refresh_tools_badge()
            self._schedule_auto_scan(initial=True)

            if self.cfg.supabase_anon_key and self.cfg.user_id:
                self._refresh_orders_async()

        # ---------- Layout principal ----------
        def _build_sidebar(self) -> None:
            sb = ctk.CTkFrame(self, width=230, corner_radius=0)
            sb.grid(row=0, column=0, sticky="nsew")
            sb.grid_rowconfigure(6, weight=1)
            sb.grid_propagate(False)

            ctk.CTkLabel(
                sb,
                text="TallerFix PC",
                font=ctk.CTkFont(size=22, weight="bold"),
                text_color=("#1D4ED8", "#60A5FA"),
            ).grid(row=0, column=0, padx=20, pady=(24, 2), sticky="w")
            ctk.CTkLabel(
                sb,
                text=f"Banco de Servicio · v{APP_VERSION}",
                font=ctk.CTkFont(size=12),
                text_color=("gray35", "gray70"),
            ).grid(row=1, column=0, padx=20, pady=(0, 18), sticky="w")

            self.nav_buttons: Dict[str, ctk.CTkButton] = {}
            nav_items = [
                ("usb", "USB / Diagnostico"),
                ("orders", "Ordenes Supabase"),
                ("ai", "Asistente Ollama"),
            ]
            for idx, (key, label) in enumerate(nav_items, start=2):
                btn = ctk.CTkButton(
                    sb,
                    text=label,
                    anchor="w",
                    height=40,
                    corner_radius=10,
                    command=lambda k=key: self._show_page(k),
                )
                btn.grid(row=idx, column=0, padx=14, pady=5, sticky="ew")
                self.nav_buttons[key] = btn

            self.tools_status_lbl = ctk.CTkLabel(
                sb,
                text="ADB: verificando...",
                font=ctk.CTkFont(size=11),
                wraplength=190,
                justify="left",
            )
            self.tools_status_lbl.grid(row=7, column=0, padx=18, pady=(0, 8), sticky="w")

            self.account_status_lbl = ctk.CTkLabel(
                sb,
                text=self._account_summary_text(),
                font=ctk.CTkFont(size=11),
                wraplength=190,
                justify="left",
                text_color=("gray35", "gray70"),
            )
            self.account_status_lbl.grid(row=8, column=0, padx=18, pady=(0, 12), sticky="w")

            self.theme_switch = ctk.CTkSwitch(
                sb,
                text="Modo Oscuro",
                command=self._toggle_theme,
            )
            if self.cfg.appearance_mode == "dark":
                self.theme_switch.select()
            self.theme_switch.grid(row=9, column=0, padx=18, pady=(0, 20), sticky="w")

        def _build_pages(self) -> None:
            self.container = ctk.CTkFrame(self, fg_color="transparent")
            self.container.grid(row=0, column=1, sticky="nsew", padx=18, pady=16)
            self.container.grid_columnconfigure(0, weight=1)
            self.container.grid_rowconfigure(0, weight=1)

            self.pages: Dict[str, ctk.CTkFrame] = {
                "usb": self._build_usb_page(self.container),
                "orders": self._build_orders_page(self.container),
                "ai": self._build_ai_page(self.container),
            }

        def _show_page(self, key: str) -> None:
            self.current_page = key
            for name, frame in self.pages.items():
                if name == key:
                    frame.grid(row=0, column=0, sticky="nsew")
                else:
                    frame.grid_forget()
            for name, btn in self.nav_buttons.items():
                if name == key:
                    btn.configure(fg_color=("#2563EB", "#2563EB"), text_color="white")
                else:
                    btn.configure(fg_color="transparent", text_color=("gray15", "gray90"))

        def _toggle_theme(self) -> None:
            mode = "dark" if self.theme_switch.get() == 1 else "light"
            ctk.set_appearance_mode(mode)
            self.cfg.appearance_mode = mode
            self.cfg.save()

        def _account_summary_text(self) -> str:
            if self.cfg.user_email:
                return f"Cuenta: {self.cfg.user_email}"
            return "Cuenta: Sin sesion"

        def _refresh_tools_badge(self) -> None:
            adb = self.usb.resolve_adb()
            fb = self.usb.resolve_fastboot()
            if adb and fb:
                self.tools_status_lbl.configure(
                    text="ADB / Fastboot: Listos",
                    text_color=("#059669", "#34D399"),
                )
            elif adb:
                self.tools_status_lbl.configure(
                    text="ADB listo · Falta Fastboot",
                    text_color=("#D97706", "#FBBF24"),
                )
            else:
                self.tools_status_lbl.configure(
                    text="ADB no encontrado (descarga portatil)",
                    text_color=("#DC2626", "#F87171"),
                )

        # ---------- Pagina 1: USB / Diagnostico ----------
        def _build_usb_page(self, parent: Any) -> ctk.CTkFrame:
            page = ctk.CTkFrame(parent, fg_color="transparent")
            page.grid_columnconfigure(0, weight=1)
            page.grid_rowconfigure(2, weight=1)

            header = ctk.CTkFrame(page, corner_radius=12)
            header.grid(row=0, column=0, sticky="ew", pady=(0, 12))
            header.grid_columnconfigure(0, weight=1)

            ctk.CTkLabel(
                header,
                text="Deteccion USB en Vivo (ADB / Fastboot / Samsung)",
                font=ctk.CTkFont(size=20, weight="bold"),
            ).grid(row=0, column=0, padx=16, pady=(12, 2), sticky="w")
            self.usb_banner_lbl = ctk.CTkLabel(
                header,
                text="Conecta un equipo por USB con depuracion USB, Fastboot o Modo Download.",
                text_color=("gray35", "gray70"),
            )
            self.usb_banner_lbl.grid(row=1, column=0, padx=16, pady=(0, 12), sticky="w")

            actions_top = ctk.CTkFrame(header, fg_color="transparent")
            actions_top.grid(row=0, column=1, rowspan=2, padx=16, pady=12, sticky="e")

            ctk.CTkSwitch(actions_top, text="Auto-escanear", variable=self.auto_scan_var).pack(side="left", padx=(0, 10))
            ctk.CTkButton(actions_top, text="Escanear ahora", width=130, command=self._scan_usb_async).pack(
                side="left", padx=(0, 8)
            )
            self.dl_tools_btn = ctk.CTkButton(
                actions_top,
                text="Descargar herramientas ADB/Fastboot portatiles",
                fg_color="#0F766E",
                hover_color="#0D9488",
                command=self._download_platform_tools_async,
            )
            self.dl_tools_btn.pack(side="left")

            self.dl_progress = ctk.CTkProgressBar(page, height=8)
            self.dl_progress.set(0)
            self.dl_progress.grid(row=1, column=0, sticky="ew", pady=(0, 10))
            self.dl_progress.grid_remove()

            body = ctk.CTkFrame(page, fg_color="transparent")
            body.grid(row=2, column=0, sticky="nsew")
            body.grid_columnconfigure(0, weight=1)
            body.grid_columnconfigure(1, weight=2)
            body.grid_rowconfigure(0, weight=1)

            # Columna izquierda: lista de equipos + acciones rapidas
            left = ctk.CTkFrame(body, corner_radius=12)
            left.grid(row=0, column=0, sticky="nsew", padx=(0, 8))
            left.grid_rowconfigure(1, weight=1)
            left.grid_columnconfigure(0, weight=1)

            ctk.CTkLabel(
                left,
                text="Equipos conectados",
                font=ctk.CTkFont(size=14, weight="bold"),
            ).grid(row=0, column=0, padx=14, pady=(12, 6), sticky="w")

            self.device_list_frame = ctk.CTkScrollableFrame(left, fg_color="transparent")
            self.device_list_frame.grid(row=1, column=0, sticky="nsew", padx=8, pady=(0, 8))

            self.create_from_usb_btn = ctk.CTkButton(
                left,
                text="Crear Orden desde Equipo Conectado",
                fg_color="#10B981",
                hover_color="#059669",
                height=38,
                command=self._open_create_order_from_device,
            )
            self.create_from_usb_btn.grid(row=2, column=0, padx=12, pady=(4, 12), sticky="ew")

            # Columna derecha: ficha tecnica + botones rapidos + consola ADB
            right = ctk.CTkScrollableFrame(body, corner_radius=12)
            right.grid(row=0, column=1, sticky="nsew", padx=(8, 0))
            right.grid_columnconfigure(0, weight=1)

            ctk.CTkLabel(
                right,
                text="Ficha Tecnica y Salud de Bateria (dumpsys battery)",
                font=ctk.CTkFont(size=15, weight="bold"),
            ).grid(row=0, column=0, padx=14, pady=(12, 6), sticky="w")

            self.spec_textbox = ctk.CTkTextbox(right, height=205, font=ctk.CTkFont(family="Consolas", size=12))
            self.spec_textbox.grid(row=1, column=0, padx=14, pady=(0, 12), sticky="ew")
            self._set_spec_text("Ningun equipo seleccionado.\nConecta un telefono por USB y activa Depuracion USB.")

            ctk.CTkLabel(
                right,
                text="Acciones Rapidas",
                font=ctk.CTkFont(size=14, weight="bold"),
            ).grid(row=2, column=0, padx=14, pady=(2, 6), sticky="w")

            quick_grid = ctk.CTkFrame(right, fg_color="transparent")
            quick_grid.grid(row=3, column=0, padx=14, pady=(0, 12), sticky="ew")
            for c in range(3):
                quick_grid.grid_columnconfigure(c, weight=1)

            quick_specs = [
                ("Reiniciar Normal", lambda: self._quick_reboot("normal"), 0, 0, None),
                ("Recovery", lambda: self._quick_reboot("recovery"), 0, 1, None),
                ("Bootloader/Fastboot", lambda: self._quick_reboot("bootloader"), 0, 2, None),
                ("Modo Download Samsung", lambda: self._quick_reboot("download"), 1, 0, "#B45309"),
                ("Captura de pantalla", self._quick_screenshot, 1, 1, "#0369A1"),
                ("Diagnosticar con Ollama", self._send_device_to_ollama, 1, 2, "#6D28D9"),
            ]
            for label, fn, r, c, color in quick_specs:
                kwargs: Dict[str, Any] = {"text": label, "command": fn, "height": 34}
                if color:
                    kwargs["fg_color"] = color
                ctk.CTkButton(quick_grid, **kwargs).grid(row=r, column=c, padx=4, pady=4, sticky="ew")

            ctk.CTkLabel(
                right,
                text="Consola ADB / Fastboot",
                font=ctk.CTkFont(size=14, weight="bold"),
            ).grid(row=4, column=0, padx=14, pady=(4, 4), sticky="w")

            chip_bar = ctk.CTkFrame(right, fg_color="transparent")
            chip_bar.grid(row=5, column=0, padx=14, pady=(0, 6), sticky="ew")
            for chip_lbl, chip_cmd in [
                ("dumpsys battery", "shell dumpsys battery"),
                ("Resolucion", "shell wm size"),
                ("IP Wi-Fi", "shell ip addr show wlan0"),
                ("adb devices", "devices -l"),
                ("fastboot devices", "fastboot devices"),
            ]:
                ctk.CTkButton(
                    chip_bar,
                    text=chip_lbl,
                    height=26,
                    width=88,
                    fg_color=("gray75", "gray30"),
                    text_color=("gray10", "gray95"),
                    command=lambda cc=chip_cmd: self._exec_console_cmd(cc),
                ).pack(side="left", padx=(0, 6))

            cmd_row = ctk.CTkFrame(right, fg_color="transparent")
            cmd_row.grid(row=6, column=0, padx=14, pady=(0, 6), sticky="ew")
            cmd_row.grid_columnconfigure(0, weight=1)
            self.console_entry = ctk.CTkEntry(
                cmd_row,
                placeholder_text="Ej: shell getprop ro.product.model  o  fastboot getvar all",
            )
            self.console_entry.grid(row=0, column=0, sticky="ew", padx=(0, 8))
            self.console_entry.bind("<Return>", lambda _e: self._exec_console_cmd(self.console_entry.get()))
            ctk.CTkButton(
                cmd_row,
                text="Ejecutar",
                width=95,
                command=lambda: self._exec_console_cmd(self.console_entry.get()),
            ).grid(row=0, column=1, padx=(0, 6))
            ctk.CTkButton(
                cmd_row,
                text="Limpiar",
                width=72,
                fg_color="gray45",
                command=lambda: self.console_output.delete("1.0", "end"),
            ).grid(row=0, column=2)

            self.console_output = ctk.CTkTextbox(right, height=175, font=ctk.CTkFont(family="Consolas", size=11))
            self.console_output.grid(row=7, column=0, padx=14, pady=(0, 14), sticky="ew")

            return page

        # ---------- Pagina 2: Ordenes Supabase ----------
        def _build_orders_page(self, parent: Any) -> ctk.CTkFrame:
            page = ctk.CTkFrame(parent, fg_color="transparent")
            page.grid_columnconfigure(0, weight=1)
            page.grid_rowconfigure(2, weight=1)

            cfg_card = ctk.CTkFrame(page, corner_radius=12)
            cfg_card.grid(row=0, column=0, sticky="ew", pady=(0, 10))
            for col in range(3):
                cfg_card.grid_columnconfigure(col, weight=1)

            ctk.CTkLabel(
                cfg_card,
                text="Sincronizacion con Supabase TallerFix",
                font=ctk.CTkFont(size=18, weight="bold"),
            ).grid(row=0, column=0, columnspan=3, padx=16, pady=(12, 6), sticky="w")

            self.sb_url_var = tk.StringVar(value=self.cfg.supabase_url)
            self.sb_key_var = tk.StringVar(value=self.cfg.supabase_anon_key)
            self.sb_taller_var = tk.StringVar(value=self.cfg.taller_id)
            self.login_email_var = tk.StringVar(value=self.cfg.user_email)
            self.login_pass_var = tk.StringVar()

            ctk.CTkLabel(cfg_card, text="Supabase URL").grid(row=1, column=0, padx=16, sticky="w")
            ctk.CTkLabel(cfg_card, text="SUPABASE_ANON_KEY (fija)").grid(row=1, column=1, padx=8, sticky="w")
            ctk.CTkLabel(cfg_card, text="Taller ID").grid(row=1, column=2, padx=(8, 16), sticky="w")

            ctk.CTkEntry(cfg_card, textvariable=self.sb_url_var).grid(row=2, column=0, padx=16, pady=(2, 8), sticky="ew")
            ctk.CTkEntry(cfg_card, textvariable=self.sb_key_var, show="*", placeholder_text="sb_publishable_...").grid(
                row=2, column=1, padx=8, pady=(2, 8), sticky="ew"
            )
            ctk.CTkEntry(cfg_card, textvariable=self.sb_taller_var).grid(row=2, column=2, padx=(8, 16), pady=(2, 8), sticky="ew")

            ctk.CTkLabel(cfg_card, text="Email cuenta TallerFix").grid(row=3, column=0, padx=16, sticky="w")
            ctk.CTkLabel(cfg_card, text="Contrasena").grid(row=3, column=1, padx=8, sticky="w")

            ctk.CTkEntry(cfg_card, textvariable=self.login_email_var, placeholder_text="tu@email.com").grid(
                row=4, column=0, padx=16, pady=(2, 12), sticky="ew"
            )
            ctk.CTkEntry(cfg_card, textvariable=self.login_pass_var, show="*").grid(
                row=4, column=1, padx=8, pady=(2, 12), sticky="ew"
            )

            auth_btns = ctk.CTkFrame(cfg_card, fg_color="transparent")
            auth_btns.grid(row=4, column=2, padx=(8, 16), pady=(2, 12), sticky="ew")
            ctk.CTkButton(auth_btns, text="Iniciar sesion", command=self._login_supabase_async).pack(
                side="left", expand=True, fill="x", padx=(0, 4)
            )
            ctk.CTkButton(
                auth_btns,
                text="Guardar config",
                fg_color="gray45",
                width=95,
                command=self._save_supabase_config,
            ).pack(side="left")

            toolbar = ctk.CTkFrame(page, fg_color="transparent")
            toolbar.grid(row=1, column=0, sticky="ew", pady=(0, 8))
            toolbar.grid_columnconfigure(0, weight=1)

            self.order_search_var = tk.StringVar()
            search_entry = ctk.CTkEntry(
                toolbar,
                textvariable=self.order_search_var,
                placeholder_text="Buscar orden por codigo, cliente, equipo o falla...",
            )
            search_entry.grid(row=0, column=0, sticky="ew", padx=(0, 8))
            search_entry.bind("<KeyRelease>", lambda _e: self._render_orders_list())

            ctk.CTkButton(toolbar, text="Actualizar ordenes", width=140, command=self._refresh_orders_async).grid(
                row=0, column=1, padx=(0, 8)
            )
            ctk.CTkButton(
                toolbar,
                text="+ Crear desde USB",
                fg_color="#10B981",
                hover_color="#059669",
                width=145,
                command=self._open_create_order_from_device,
            ).grid(row=0, column=2)

            self.orders_status_lbl = ctk.CTkLabel(page, text="", anchor="w", text_color=("gray35", "gray70"))
            self.orders_status_lbl.grid(row=3, column=0, sticky="ew", pady=(6, 0))

            self.orders_scroll = ctk.CTkScrollableFrame(page, corner_radius=12)
            self.orders_scroll.grid(row=2, column=0, sticky="nsew")
            self.orders_scroll.grid_columnconfigure(0, weight=1)

            self._render_orders_list()
            return page

        # ---------- Pagina 3: Asistente Ollama ----------
        def _build_ai_page(self, parent: Any) -> ctk.CTkFrame:
            page = ctk.CTkFrame(parent, fg_color="transparent")
            page.grid_columnconfigure(0, weight=1)
            page.grid_rowconfigure(2, weight=1)

            top = ctk.CTkFrame(page, corner_radius=12)
            top.grid(row=0, column=0, sticky="ew", pady=(0, 10))
            top.grid_columnconfigure(0, weight=2)
            top.grid_columnconfigure(1, weight=1)

            ctk.CTkLabel(
                top,
                text="Asistente Tecnico Local con Ollama (Sin Internet)",
                font=ctk.CTkFont(size=18, weight="bold"),
            ).grid(row=0, column=0, columnspan=3, padx=16, pady=(12, 6), sticky="w")

            self.ollama_url_var = tk.StringVar(value=self.cfg.ollama_url)
            self.ollama_model_var = tk.StringVar(value=self.cfg.ollama_model or "qwen2.5:3b")

            ctk.CTkEntry(top, textvariable=self.ollama_url_var, placeholder_text="http://localhost:11434").grid(
                row=1, column=0, padx=(16, 8), pady=(0, 8), sticky="ew"
            )
            self.ollama_model_menu = ctk.CTkComboBox(
                top,
                values=[self.ollama_model_var.get()],
                variable=self.ollama_model_var,
            )
            self.ollama_model_menu.grid(row=1, column=1, padx=8, pady=(0, 8), sticky="ew")
            ctk.CTkButton(top, text="Probar Ollama", width=130, command=self._test_ollama_async).grid(
                row=1, column=2, padx=(8, 16), pady=(0, 8)
            )
            self.ollama_status_lbl = ctk.CTkLabel(
                top,
                text="Conecta con http://localhost:11434 (si Ollama esta apagado, usa plantillas offline automaticas).",
                text_color=("gray35", "gray70"),
            )
            self.ollama_status_lbl.grid(row=2, column=0, columnspan=3, padx=16, pady=(0, 12), sticky="w")

            tabs = ctk.CTkTabview(page)
            tabs.grid(row=2, column=0, sticky="nsew")
            t_diag = tabs.add("Diagnostico Tecnico")
            t_wa = tabs.add("Presupuesto WhatsApp")

            # Subtab Diagnostico
            t_diag.grid_columnconfigure(0, weight=1)
            t_diag.grid_rowconfigure(1, weight=1)

            chips = ctk.CTkFrame(t_diag, fg_color="transparent")
            chips.grid(row=0, column=0, sticky="ew", pady=(4, 8))
            for lbl, prompt in QUICK_DIAGNOSTIC_PROMPTS:
                ctk.CTkButton(
                    chips,
                    text=lbl,
                    height=28,
                    fg_color=("gray75", "gray30"),
                    text_color=("gray10", "gray95"),
                    command=lambda p=prompt: self._ask_ollama_diagnostic_async(p),
                ).pack(side="left", padx=(0, 6))

            self.ai_chat_box = ctk.CTkTextbox(t_diag, wrap="word", font=ctk.CTkFont(size=13))
            self.ai_chat_box.grid(row=1, column=0, sticky="nsew", pady=(0, 8))

            ask_row = ctk.CTkFrame(t_diag, fg_color="transparent")
            ask_row.grid(row=2, column=0, sticky="ew")
            ask_row.grid_columnconfigure(0, weight=1)
            self.ai_prompt_entry = ctk.CTkEntry(
                ask_row,
                placeholder_text="Pregunta sobre cortos, consumos, lineas de carga, software o usa el equipo USB conectado...",
            )
            self.ai_prompt_entry.grid(row=0, column=0, sticky="ew", padx=(0, 8))
            self.ai_prompt_entry.bind("<Return>", lambda _e: self._submit_ai_prompt())
            ctk.CTkButton(ask_row, text="Consultar IA", width=120, command=self._submit_ai_prompt).grid(row=0, column=1, padx=(0, 6))
            ctk.CTkButton(
                ask_row,
                text="Limpiar",
                width=74,
                fg_color="gray45",
                command=lambda: (self.chat_history.clear(), self.ai_chat_box.delete("1.0", "end")),
            ).grid(row=0, column=2)

            # Subtab Presupuesto WhatsApp
            t_wa.grid_columnconfigure(0, weight=1)
            t_wa.grid_columnconfigure(1, weight=1)

            self.wa_client_var = tk.StringVar()
            self.wa_device_var = tk.StringVar()
            self.wa_repair_var = tk.StringVar()
            self.wa_price_var = tk.StringVar()
            self.wa_delay_var = tk.StringVar(value="24 a 48 hs")
            self.wa_warranty_var = tk.StringVar(value="30 dias")

            fields = [
                ("Cliente", self.wa_client_var, 0, 0),
                ("Equipo", self.wa_device_var, 0, 1),
                ("Reparacion / Falla", self.wa_repair_var, 1, 0),
                ("Precio estimado ($)", self.wa_price_var, 1, 1),
                ("Demora", self.wa_delay_var, 2, 0),
                ("Garantia", self.wa_warranty_var, 2, 1),
            ]
            for lbl, var, r, c in fields:
                cell = ctk.CTkFrame(t_wa, fg_color="transparent")
                cell.grid(row=r, column=c, padx=6, pady=4, sticky="ew")
                ctk.CTkLabel(cell, text=lbl, font=ctk.CTkFont(size=12, weight="bold")).pack(anchor="w")
                ctk.CTkEntry(cell, textvariable=var).pack(fill="x")

            wa_btns = ctk.CTkFrame(t_wa, fg_color="transparent")
            wa_btns.grid(row=3, column=0, columnspan=2, padx=6, pady=8, sticky="ew")
            ctk.CTkButton(wa_btns, text="Redactar con Ollama", command=self._generate_wa_quote_async).pack(
                side="left", expand=True, fill="x", padx=(0, 6)
            )
            ctk.CTkButton(
                wa_btns,
                text="Plantilla instantanea",
                fg_color="gray45",
                command=self._fill_wa_template,
            ).pack(side="left", expand=True, fill="x", padx=6)
            ctk.CTkButton(
                wa_btns,
                text="Copiar mensaje",
                fg_color="#10B981",
                hover_color="#059669",
                command=self._copy_wa_quote,
            ).pack(side="left", expand=True, fill="x", padx=(6, 0))

            self.wa_output_box = ctk.CTkTextbox(t_wa, height=220, wrap="word", font=ctk.CTkFont(size=13))
            self.wa_output_box.grid(row=4, column=0, columnspan=2, padx=6, pady=(4, 8), sticky="nsew")
            t_wa.grid_rowconfigure(4, weight=1)

            return page

        # ---------- Logica USB ----------
        def _set_spec_text(self, text: str) -> None:
            self.spec_textbox.configure(state="normal")
            self.spec_textbox.delete("1.0", "end")
            self.spec_textbox.insert("1.0", text)
            self.spec_textbox.configure(state="disabled")

        def _append_console(self, text: str) -> None:
            if not text:
                return
            self.console_output.insert("end", f"{text}\n")
            self.console_output.see("end")

        def _schedule_auto_scan(self, initial: bool = False) -> None:
            if initial or self.auto_scan_var.get():
                self._scan_usb_async()
            self.after(DEFAULT_SCAN_INTERVAL_MS, self._schedule_auto_scan)

        def _scan_usb_async(self) -> None:
            if self.scan_busy:
                return
            self.scan_busy = True

            def worker() -> None:
                try:
                    found = self.usb.scan_devices()
                    self.after(0, lambda: self._on_devices_scanned(found))
                finally:
                    self.scan_busy = False

            threading.Thread(target=worker, daemon=True).start()

        def _on_devices_scanned(self, found: List[ConnectedDeviceInfo]) -> None:
            self._refresh_tools_badge()
            prev_serial = self.selected_device.serial if self.selected_device else None
            self.devices = found

            for w in self.device_list_frame.winfo_children():
                w.destroy()

            if not found:
                self.selected_device = None
                self.usb_banner_lbl.configure(
                    text="Sin equipos detectados. Verifica cable de datos y Depuracion USB."
                )
                ctk.CTkLabel(
                    self.device_list_frame,
                    text="Ningun equipo conectado.",
                    text_color=("gray40", "gray65"),
                ).pack(pady=16)
                self._set_spec_text("Ningun equipo conectado.\n\nConecta un Android con Depuracion USB, Fastboot o Modo Download.")
                return

            self.usb_banner_lbl.configure(text=f"{len(found)} equipo(s) detectado(s) por USB.")
            selected_match = next((d for d in found if d.serial == prev_serial), found[0])
            self.selected_device = selected_match

            for dev in found:
                is_sel = dev.serial == selected_match.serial
                btn = ctk.CTkButton(
                    self.device_list_frame,
                    text=f"{dev.commercial_name or dev.model_code or dev.serial}\n{dev.mode.upper()} · {dev.state} · {dev.serial}",
                    height=58,
                    anchor="w",
                    fg_color=("#2563EB", "#2563EB") if is_sel else ("gray85", "gray22"),
                    text_color="white" if is_sel else ("gray15", "gray90"),
                    command=lambda d=dev: self._select_device(d),
                )
                btn.pack(fill="x", pady=4)

            self._render_selected_device_specs()

        def _select_device(self, dev: ConnectedDeviceInfo) -> None:
            self.selected_device = dev
            self._on_devices_scanned(self.devices)

        def _render_selected_device_specs(self) -> None:
            dev = self.selected_device
            if not dev:
                return
            bat = dev.battery or {}
            pct_str = f"{bat['percent']}%" if bat.get("percent") is not None else "N/D"
            volt_str = (
                f"{bat['voltage_mv']} mV ({bat['voltage_v']} V)"
                if bat.get("voltage_mv") is not None
                else "N/D"
            )
            temp_str = f"{bat['temperature_c']} C" if bat.get("temperature_c") is not None else "N/D"
            android_str = f"{dev.android_version or 'N/D'}" + (
                f"  (SDK {dev.sdk_level})" if dev.sdk_level else ""
            )
            lines = [
                f"Marca:               {dev.brand or 'N/D'}",
                f"Modelo comercial:    {dev.commercial_name or 'N/D'}",
                f"Codigo tecnico:      {dev.model_code or 'N/D'}  (ro.product.model)",
                f"Serial USB:          {dev.serial}",
                f"Modo / Estado:       {dev.mode.upper()} / {dev.state}",
                f"Version Android:     {android_str}",
                f"Parche seguridad:    {dev.security_patch or 'N/D'}",
                f"Bootloader:          {dev.bootloader_status}",
                f"Root (su):           {dev.root_status}",
                "------------------------------------------------------",
                f"Bateria (%):         {pct_str}",
                f"Salud real:          {bat.get('health_label', 'N/D')}",
                f"Estado carga:        {bat.get('status_label', 'N/D')} ({bat.get('charging_source', 'Sin cargador')})",
                f"Voltaje:             {volt_str}",
                f"Temperatura:         {temp_str}",
            ]
            self._set_spec_text("\n".join(lines))

        def _download_platform_tools_async(self) -> None:
            self.dl_tools_btn.configure(state="disabled")
            self.dl_progress.grid()
            self.dl_progress.set(0.05)

            def on_prog(pct: float, msg: str) -> None:
                self.after(0, lambda: (self.dl_progress.set(pct), self.usb_banner_lbl.configure(text=msg)))

            def worker() -> None:
                try:
                    dest = self.usb.download_platform_tools(progress_cb=on_prog)
                    self.after(
                        0,
                        lambda: (
                            self.dl_tools_btn.configure(state="normal"),
                            self._refresh_tools_badge(),
                            self._append_console(f"[OK] Herramientas portatiles listas en: {dest}"),
                            messagebox.showinfo(
                                "Descarga completa",
                                f"ADB y Fastboot portatiles instalados en:\n{dest}",
                            ),
                            self._scan_usb_async(),
                        ),
                    )
                except Exception as exc:
                    self.after(
                        0,
                        lambda e=exc: (
                            self.dl_tools_btn.configure(state="normal"),
                            self.usb_banner_lbl.configure(text=f"Error descargando platform-tools: {e}"),
                            messagebox.showerror("Error de descarga", str(e)),
                        ),
                    )

            threading.Thread(target=worker, daemon=True).start()

        def _quick_reboot(self, target: str) -> None:
            dev = self.selected_device
            if not dev:
                messagebox.showinfo("Sin equipo", "Conecta y selecciona un equipo primero.")
                return

            def worker() -> None:
                ok, msg = self.usb.reboot(dev, target)
                self.after(0, lambda: self._append_console(f"[Reboot {target}] {'OK' if ok else 'ERROR'}: {msg}"))

            threading.Thread(target=worker, daemon=True).start()

        def _quick_screenshot(self) -> None:
            dev = self.selected_device
            if not dev:
                messagebox.showinfo("Sin equipo", "Conecta y selecciona un equipo en modo ADB primero.")
                return

            def worker() -> None:
                ok, msg = self.usb.capture_screenshot(dev)
                if ok:
                    self.after(
                        0,
                        lambda: (
                            self._append_console(f"[Captura guardada] {msg}"),
                            messagebox.showinfo("Captura guardada", f"Imagen guardada en:\n{msg}"),
                        ),
                    )
                else:
                    self.after(0, lambda: self._append_console(f"[Captura ERROR] {msg}"))

            threading.Thread(target=worker, daemon=True).start()

        def _exec_console_cmd(self, raw_cmd: str) -> None:
            clean = (raw_cmd or "").strip()
            if not clean:
                return
            serial = self.selected_device.serial if self.selected_device else ""
            self._append_console(f"> {clean}")
            self.console_entry.delete(0, "end")

            def worker() -> None:
                output = self.usb.run_console_command(clean, selected_serial=serial)
                self.after(0, lambda: self._append_console(output))

            threading.Thread(target=worker, daemon=True).start()

        def _send_device_to_ollama(self) -> None:
            dev = self.selected_device
            self._show_page("ai")
            if dev:
                self.wa_device_var.set(dev.format_device_model_for_order())
                prompt = (
                    f"Analiza este equipo detectado por USB y sugiere que revisar primero:\n"
                    f"{dev.format_technical_notes_for_order()}"
                )
                self._ask_ollama_diagnostic_async(prompt)

        # ---------- Logica Supabase ----------
        def _save_supabase_config(self) -> None:
            self.cfg.supabase_url = normalize_url(self.sb_url_var.get(), DEFAULT_SUPABASE_URL)
            self.cfg.supabase_anon_key = self.sb_key_var.get().strip()
            self.cfg.taller_id = self.sb_taller_var.get().strip() or DEFAULT_TALLER_ID
            self.cfg.save()
            self.orders_status_lbl.configure(text="Configuracion de Supabase guardada localmente.")

        def _login_supabase_async(self) -> None:
            self._save_supabase_config()
            email = self.login_email_var.get().strip()
            pwd = self.login_pass_var.get()
            self.orders_status_lbl.configure(text="Iniciando sesion en TallerFix...")

            def worker() -> None:
                try:
                    sess = self.supabase.sign_in(self.cfg.supabase_url, self.cfg.supabase_anon_key, email, pwd)
                    self.cfg.user_id = sess["user_id"]
                    self.cfg.user_email = sess["email"]
                    self.cfg.access_token = sess["access_token"]
                    self.cfg.refresh_token = sess["refresh_token"]
                    self.cfg.save()
                    self.after(
                        0,
                        lambda: (
                            self.account_status_lbl.configure(text=self._account_summary_text()),
                            self.orders_status_lbl.configure(text=f"Sesion iniciada: {sess['email']}"),
                            self._refresh_orders_async(),
                        ),
                    )
                except Exception as exc:
                    self.after(
                        0,
                        lambda e=exc: (
                            self.orders_status_lbl.configure(text=f"Error de sesion: {e}"),
                            messagebox.showerror("Error Supabase Auth", str(e)),
                        ),
                    )

            threading.Thread(target=worker, daemon=True).start()

        def _refresh_orders_async(self) -> None:
            self._save_supabase_config()
            self.orders_status_lbl.configure(text="Descargando ordenes desde Supabase...")

            def worker() -> None:
                try:
                    rows = self.supabase.fetch_orders(
                        self.cfg.supabase_url,
                        self.cfg.supabase_anon_key,
                        self.cfg.taller_id,
                        self.cfg.user_id,
                    )
                    self.after(0, lambda: self._on_orders_loaded(rows))
                except Exception as exc:
                    self.after(
                        0,
                        lambda e=exc: self.orders_status_lbl.configure(text=f"No se pudieron cargar ordenes: {e}"),
                    )

            threading.Thread(target=worker, daemon=True).start()

        def _on_orders_loaded(self, rows: List[Dict[str, Any]]) -> None:
            self.orders = rows
            self.orders_status_lbl.configure(text=f"{len(rows)} orden(es) sincronizadas desde Supabase.")
            self._render_orders_list()

        def _render_orders_list(self) -> None:
            for w in self.orders_scroll.winfo_children():
                w.destroy()

            q = self.order_search_var.get().strip().lower()
            visible = []
            for row in self.orders:
                haystack = " ".join(
                    str(row.get(k) or "")
                    for k in ("order_code", "client_name", "device_model", "reported_issue", "status")
                ).lower()
                if not q or q in haystack:
                    visible.append(row)

            if not visible:
                ctk.CTkLabel(
                    self.orders_scroll,
                    text="No hay ordenes para mostrar. Inicia sesion y toca 'Actualizar ordenes'.",
                    text_color=("gray40", "gray65"),
                ).pack(pady=24)
                return

            for row in visible[:100]:
                card = ctk.CTkFrame(self.orders_scroll, corner_radius=10)
                card.pack(fill="x", padx=8, pady=5)
                card.grid_columnconfigure(0, weight=1)

                code = str(row.get("order_code") or "ORD")
                client = str(row.get("client_name") or "Sin nombre")
                model = str(row.get("device_model") or "Equipo")
                issue = str(row.get("reported_issue") or "")
                status_raw = str(row.get("status") or "RECIBIDO")
                status_lbl = STATUS_LABELS.get(status_raw, status_raw)
                budget = row.get("estimated_budget") or 0

                ctk.CTkLabel(
                    card,
                    text=f"{code}  ·  {client}  ·  {model}",
                    font=ctk.CTkFont(size=14, weight="bold"),
                ).grid(row=0, column=0, padx=12, pady=(8, 2), sticky="w")
                ctk.CTkLabel(
                    card,
                    text=f"{status_lbl}  |  Falla: {issue}  |  Presupuesto: ${budget:,.0f}",
                    text_color=("gray35", "gray75"),
                ).grid(row=1, column=0, padx=12, pady=(0, 8), sticky="w")

                ctk.CTkButton(
                    card,
                    text="Presupuestar WA",
                    width=130,
                    height=30,
                    command=lambda r=row: self._prefill_wa_from_order(r),
                ).grid(row=0, column=1, rowspan=2, padx=12, pady=8)

        def _prefill_wa_from_order(self, order: Dict[str, Any]) -> None:
            self.wa_client_var.set(str(order.get("client_name") or ""))
            self.wa_device_var.set(str(order.get("device_model") or ""))
            self.wa_repair_var.set(str(order.get("reported_issue") or ""))
            budget = order.get("estimated_budget") or 0
            self.wa_price_var.set(f"${float(budget):,.0f}" if budget else "")
            self._show_page("ai")

        def _open_create_order_from_device(self) -> None:
            CreateOrderModal(self, self.selected_device, self._upload_order_async)

        def _upload_order_async(self, payload: Dict[str, Any]) -> None:
            self._save_supabase_config()
            self._show_page("orders")
            self.orders_status_lbl.configure(text=f"Subiendo orden {payload['order_code']} a Supabase...")

            def worker() -> None:
                try:
                    self.supabase.upsert_order(self.cfg.supabase_url, self.cfg.supabase_anon_key, payload)
                    self.after(
                        0,
                        lambda: (
                            messagebox.showinfo(
                                "Orden creada",
                                f"Orden {payload['order_code']} guardada en Supabase correctamente.",
                            ),
                            self._refresh_orders_async(),
                        ),
                    )
                except Exception as exc:
                    self.after(
                        0,
                        lambda e=exc: (
                            self.orders_status_lbl.configure(text=f"Error al crear orden: {e}"),
                            messagebox.showerror("Error al guardar orden", str(e)),
                        ),
                    )

            threading.Thread(target=worker, daemon=True).start()

        # ---------- Logica Ollama ----------
        def _test_ollama_async(self) -> None:
            url = normalize_url(self.ollama_url_var.get(), DEFAULT_OLLAMA_URL)
            self.cfg.ollama_url = url
            self.cfg.save()
            self.ollama_status_lbl.configure(text=f"Probando {url} ...")

            def worker() -> None:
                try:
                    models = self.ollama.fetch_models(url)
                    self.after(0, lambda: self._on_ollama_models(models))
                except Exception as exc:
                    self.after(
                        0,
                        lambda e=exc: self.ollama_status_lbl.configure(
                            text=f"Ollama no disponible ({e}). Se usara respaldo offline."
                        ),
                    )

            threading.Thread(target=worker, daemon=True).start()

        def _on_ollama_models(self, models: List[str]) -> None:
            self.ollama_models = models
            if models:
                self.ollama_model_menu.configure(values=models)
                if self.ollama_model_var.get() not in models:
                    self.ollama_model_var.set(models[0])
                self.cfg.ollama_model = self.ollama_model_var.get()
                self.cfg.save()
                self.ollama_status_lbl.configure(
                    text=f"Ollama activo! {len(models)} modelo(s) local(es) detectado(s).",
                    text_color=("#059669", "#34D399"),
                )
            else:
                self.ollama_status_lbl.configure(
                    text="Ollama respondio OK pero no hay modelos descargados (ejecuta 'ollama pull qwen2.5:3b')."
                )

        def _append_chat(self, speaker: str, text: str) -> None:
            self.ai_chat_box.insert("end", f"{speaker}:\n{text}\n\n")
            self.ai_chat_box.see("end")

        def _submit_ai_prompt(self) -> None:
            prompt = self.ai_prompt_entry.get().strip()
            if not prompt:
                return
            self.ai_prompt_entry.delete(0, "end")
            self._ask_ollama_diagnostic_async(prompt)

        def _ask_ollama_diagnostic_async(self, question: str) -> None:
            url = normalize_url(self.ollama_url_var.get(), DEFAULT_OLLAMA_URL)
            model = self.ollama_model_var.get().strip()
            self.cfg.ollama_url = url
            self.cfg.ollama_model = model
            self.cfg.save()

            dev = self.selected_device
            context_prompt = question
            if dev is not None:
                context_prompt = (
                    f"Equipo conectado: {dev.format_device_model_for_order()} (serial {dev.serial}, "
                    f"Android {dev.android_version or 'N/D'}, bateria {dev.battery.get('percent', 'N/D')}% "
                    f"{dev.battery.get('health_label', '')}).\nConsulta: {question}"
                )

            self._append_chat("Tecnico", question)
            self.ollama_status_lbl.configure(text="Generando respuesta...")
            history_copy = list(self.chat_history)

            def worker() -> None:
                try:
                    reply = self.ollama.generate_chat(
                        base_url=url,
                        model=model,
                        system_prompt=WORKSHOP_AI_SYSTEM_PROMPT,
                        user_prompt=context_prompt,
                        history=history_copy,
                    )
                    tag = f"Ollama ({model})"
                except Exception:
                    reply = build_offline_diagnostic_reply(dev, question)
                    tag = "Respaldo Offline (Ollama no activo)"
                self.chat_history.append(("user", question))
                self.chat_history.append(("assistant", reply))
                self.after(
                    0,
                    lambda: (
                        self._append_chat(tag, reply),
                        self.ollama_status_lbl.configure(text=f"Listo ({tag})."),
                    ),
                )

            threading.Thread(target=worker, daemon=True).start()

        def _fill_wa_template(self) -> None:
            msg = build_fallback_whatsapp_quote(
                client_name=self.wa_client_var.get(),
                device_model=self.wa_device_var.get(),
                repair_summary=self.wa_repair_var.get(),
                price_text=self.wa_price_var.get(),
                delay_text=self.wa_delay_var.get(),
                warranty_text=self.wa_warranty_var.get(),
            )
            self.wa_output_box.delete("1.0", "end")
            self.wa_output_box.insert("1.0", msg)

        def _generate_wa_quote_async(self) -> None:
            url = normalize_url(self.ollama_url_var.get(), DEFAULT_OLLAMA_URL)
            model = self.ollama_model_var.get().strip()
            prompt = (
                "Redacta un mensaje breve y cordial de presupuesto para WhatsApp con:\n"
                f"- Cliente: {self.wa_client_var.get() or 'Cliente'}\n"
                f"- Equipo: {self.wa_device_var.get() or 'tu celular'}\n"
                f"- Trabajo: {self.wa_repair_var.get() or 'reparacion tecnica'}\n"
                f"- Precio: {self.wa_price_var.get() or 'a confirmar'}\n"
                f"- Demora: {self.wa_delay_var.get() or '24 a 48 hs'}\n"
                f"- Garantia: {self.wa_warranty_var.get() or '30 dias'}"
            )
            self.ollama_status_lbl.configure(text="Redactando presupuesto WhatsApp...")

            def worker() -> None:
                try:
                    msg = self.ollama.generate_chat(
                        base_url=url,
                        model=model,
                        system_prompt=WHATSAPP_QUOTE_SYSTEM_PROMPT,
                        user_prompt=prompt,
                    )
                    status = f"Presupuesto generado con Ollama ({model})."
                except Exception:
                    msg = build_fallback_whatsapp_quote(
                        client_name=self.wa_client_var.get(),
                        device_model=self.wa_device_var.get(),
                        repair_summary=self.wa_repair_var.get(),
                        price_text=self.wa_price_var.get(),
                        delay_text=self.wa_delay_var.get(),
                        warranty_text=self.wa_warranty_var.get(),
                    )
                    status = "Ollama apagado: se genero plantilla profesional instantanea."
                self.after(
                    0,
                    lambda: (
                        self.wa_output_box.delete("1.0", "end"),
                        self.wa_output_box.insert("1.0", msg),
                        self.ollama_status_lbl.configure(text=status),
                    ),
                )

            threading.Thread(target=worker, daemon=True).start()

        def _copy_wa_quote(self) -> None:
            text = self.wa_output_box.get("1.0", "end").strip()
            if not text:
                return
            self.clipboard_clear()
            self.clipboard_append(text)
            self.ollama_status_lbl.configure(text="Mensaje copiado al portapapeles!")

    app = TallerFixPCApp()
    app.mainloop()


if __name__ == "__main__":
    launch_gui()
