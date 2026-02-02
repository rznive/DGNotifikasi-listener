const { createClient } = require('@supabase/supabase-js');
const { success, error: errorResponse } = require('../utils/response');
require('dotenv').config();

const supabase = createClient(process.env.SUPABASE_URL, process.env.SUPABASE_KEY);

const addNotification = async (req, res) => {
  try {
    const payload = req.body;
    // if (!payload.packageName || !payload.postedAt) {
    //   return res.status(400).json(errorResponse('packageName dan postedAt wajib diisi', null, 400));
    // }
    const { data, error } = await supabase
      .from('notifications')
      .insert([
        {
          device_id: payload.deviceId || null,
          package_name: payload.packageName,
          app_name: payload.appName || null,
          title: payload.title || null,
          text: payload.text || null,
          sub_text: payload.subText || null,  
          big_text: payload.bigText || null,
          posted_at: payload.postedAt,
          amount_detected: payload.amountDetected || null
        }
      ]);
    if (error) throw error;
    res.json(success(data, 'Notifikasi berhasil disimpan'));
  } catch (err) {
    res.status(500).json(errorResponse('Gagal menyimpan notifikasi', err));
  }
};

const getNotifications = async (req, res) => {
  try {
    const { packageName } = req.query;
    let query = supabase.from('notifications').select('*').order('posted_at', { ascending: false });

    if (packageName) {
      query = query.eq('package_name', packageName);
    }

    const { data, error } = await query;
    if (error) throw error;

    res.json(success(data, 'Berhasil mengambil notifikasi'));
  } catch (err) {
    res.status(500).json(errorResponse('Gagal mengambil notifikasi', err));
  }
};

module.exports = { addNotification, getNotifications };
