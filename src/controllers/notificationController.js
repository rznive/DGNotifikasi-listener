const { createClient } = require("@supabase/supabase-js");
const { success, error: errorResponse } = require("../utils/response");
require("dotenv").config();

const supabase = createClient(
  process.env.SUPABASE_URL,
  process.env.SUPABASE_KEY,
);

const TTS_BASE_URL =
  "https://www.google.com/speech-api/v2/synthesize" +
  "?enc=mpeg&client=chromium" +
  "&key=AIzaSyA2KlwBX3mkFo30om9LUFYQhpqLoa_BNhE" +
  "&lang=id-id&speed=0.5&pitch=0.5";

const angkaKeTeks = (num) => {
  const satuan = [
    "nol",
    "satu",
    "dua",
    "tiga",
    "empat",
    "lima",
    "enam",
    "tujuh",
    "delapan",
    "sembilan",
  ];

  if (num < 10) return satuan[num];
  if (num === 10) return "sepuluh";
  if (num === 11) return "sebelas";
  if (num < 20) return `${satuan[num - 10]} belas`;
  if (num < 100)
    return `${satuan[Math.floor(num / 10)]} puluh ${num % 10 ? satuan[num % 10] : ""}`.trim();
  if (num < 1000)
    return `${satuan[Math.floor(num / 100)]} ratus ${angkaKeTeks(num % 100)}`.trim();
  if (num < 1000000)
    return `${angkaKeTeks(Math.floor(num / 1000))} ribu ${angkaKeTeks(num % 1000)}`.trim();

  return num.toString();
};

const parseBigText = (bigText) => {
  if (!bigText) return null;

  const text = bigText.toLowerCase();

  const nominalMatch = text.match(/rp\s?([\d\.]+)/i);
  if (!nominalMatch) return null;

  const nominal = parseInt(nominalMatch[1].replace(/\./g, ""), 10);
  const nominalText = `${angkaKeTeks(nominal)} rupiah`;

  let source = "dompet digital";
  const sourceMatch = text.match(/via\s([a-z]+)/i);
  if (sourceMatch) {
    source = sourceMatch[1].toLowerCase();
  }

  return `pembayaran diterima sebesar ${nominalText} dari ${source}, terima kasih leng celeng`;
};

const addNotification = async (req, res) => {
  try {
    const payload = req.body;

    const { data, error } = await supabase.from("notifications").insert([
      {
        device_id: payload.deviceId || null,
        package_name: payload.packageName,
        app_name: payload.appName || null,
        title: payload.title || null,
        text: payload.text || null,
        sub_text: payload.subText || null,
        big_text: payload.bigText || null,
        posted_at: payload.postedAt,
        amount_detected: payload.amountDetected || null,
      },
    ]);

    if (error) throw error;
    res.json(success(data, "Notifikasi berhasil disimpan"));
  } catch (err) {
    res.status(500).json(errorResponse("Gagal menyimpan notifikasi", err));
  }
};

const getNotifications = async (req, res) => {
  try {
    const { packageName } = req.query;

    let query = supabase
      .from("notifications")
      .select("*")
      .order("posted_at", { ascending: false });

    if (packageName) {
      query = query.eq("package_name", packageName);
    }

    query = query.filter("title", "ilike", "%Cek saldo DANA Bisnismu%");

    const { data, error } = await query;
    if (error) throw error;

    const notifications = data.map((item) => {
      const parsed = parseBigText(item.big_text);
      return {
        ...item,
        bigtext_parsing: parsed,
        tts_url: parsed
          ? `${TTS_BASE_URL}&text=${encodeURIComponent(parsed)}`
          : null,
      };
    });

    const total_saldo = data.reduce(
      (sum, item) => sum + (item.amount_detected || 0),
      0,
    );

    res.json(
      success(
        { notifications, total_saldo },
        "Berhasil mengambil notifikasi yang difilter",
      ),
    );
  } catch (err) {
    res.status(500).json(errorResponse("Gagal mengambil notifikasi", err));
  }
};

module.exports = { addNotification, getNotifications };
