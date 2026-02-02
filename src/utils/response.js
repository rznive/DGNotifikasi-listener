function success(data = null, message = 'Success') {
  return {
    success: true,
    message,
    data,
    error: null
  };
}

function error(message = 'Something went wrong', error = null, code = 500) {
  return {
    success: false,
    message,
    data: null,
    error,
    code
  };
}

module.exports = { success, error };
