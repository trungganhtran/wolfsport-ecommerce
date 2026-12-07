/**
 * WolfSport - Kiểm tra dữ liệu phía Client (JavaScript).
 * Server (Bean Validation) vẫn kiểm tra lại.
 */
(function () {
  "use strict";

  var EMAIL_RE = /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/;
  var PHONE_RE = /^0\d{9,10}$/;

  function required(msg) {
    return function (v) {
      return v.trim() === "" ? msg : "";
    };
  }
  function maxLen(n, msg) {
    return function (v) {
      return v.length > n ? msg || "Tối đa " + n + " ký tự" : "";
    };
  }
  function minLen(n, msg) {
    return function (v) {
      return v !== "" && v.length < n ? msg || "Tối thiểu " + n + " ký tự" : "";
    };
  }
  function email(msg) {
    return function (v) {
      return v.trim() !== "" && !EMAIL_RE.test(v.trim())
        ? msg || "Email không hợp lệ"
        : "";
    };
  }
  function phone(msg) {
    return function (v) {
      return v.trim() !== "" && !PHONE_RE.test(v.trim())
        ? msg || "Số điện thoại gồm 10-11 số, bắt đầu bằng 0"
        : "";
    };
  }
  function sameAs(otherId, msg) {
    return function (v, form) {
      var other = form.querySelector("#" + otherId);
      return other && v !== other.value ? msg : "";
    };
  }
  function number(opts) {
    return function (v) {
      if (v.trim() === "") {
        return "";
      }
      var n = Number(v);
      if (isNaN(n)) {
        return "Vui lòng nhập một số";
      }
      if (opts.integer && !Number.isInteger(n)) {
        return "Vui lòng nhập số nguyên";
      }
      if (opts.min !== undefined && n < opts.min) {
        return opts.minMsg || "Giá trị phải từ " + opts.min + " trở lên";
      }
      if (opts.max !== undefined && n > opts.max) {
        return "Giá trị không được vượt quá " + opts.max;
      }
      return "";
    };
  }

  // Quy tắc theo từng form (khóa = id của form, rồi id của ô nhập)
  var RULES = {
    loginForm: {
      email: [required("Vui lòng nhập email"), email()],
      password: [required("Vui lòng nhập mật khẩu")],
    },
    registerForm: {
      fullName: [
        required("Vui lòng nhập họ tên"),
        maxLen(100, "Họ tên tối đa 100 ký tự"),
      ],
      email: [
        required("Vui lòng nhập email"),
        email(),
        maxLen(150, "Email tối đa 150 ký tự"),
      ],
      password: [
        required("Vui lòng nhập mật khẩu"),
        minLen(6, "Mật khẩu từ 6 đến 50 ký tự"),
        maxLen(50, "Mật khẩu từ 6 đến 50 ký tự"),
      ],
      confirmPassword: [
        required("Vui lòng nhập lại mật khẩu"),
        sameAs("password", "Mật khẩu nhập lại không khớp"),
      ],
      phone: [phone()],
      address: [maxLen(255, "Địa chỉ tối đa 255 ký tự")],
    },
    checkoutForm: {
      receiverName: [
        required("Vui lòng nhập tên người nhận"),
        maxLen(100, "Tên người nhận tối đa 100 ký tự"),
      ],
      receiverPhone: [required("Vui lòng nhập số điện thoại"), phone()],
      shippingAddress: [
        required("Vui lòng nhập địa chỉ giao hàng"),
        maxLen(255, "Địa chỉ tối đa 255 ký tự"),
      ],
      note: [maxLen(500, "Ghi chú tối đa 500 ký tự")],
    },
    productForm: {
      productName: [
        required("Tên sản phẩm không được để trống"),
        maxLen(150, "Tên sản phẩm tối đa 150 ký tự"),
      ],
      categoryId: [required("Vui lòng chọn danh mục")],
      price: [
        required("Vui lòng nhập giá"),
        number({ min: 0, minMsg: "Giá phải lớn hơn hoặc bằng 0" }),
      ],
      stockQuantity: [
        required("Vui lòng nhập số lượng tồn kho"),
        number({
          min: 0,
          integer: true,
          minMsg: "Số lượng tồn kho phải lớn hơn hoặc bằng 0",
        }),
      ],
      imageUrl: [maxLen(500, "Link ảnh tối đa 500 ký tự")],
    },
    categoryForm: {
      categoryName: [
        required("Tên danh mục không được để trống"),
        maxLen(100, "Tên danh mục tối đa 100 ký tự"),
      ],
    },
  };

  // Hiển thị / xóa lỗi (class của Bootstrap)
  function feedbackOf(input) {
    var next = input.nextElementSibling;
    while (next) {
      if (next.classList.contains("js-feedback")) {
        return next;
      }
      next = next.nextElementSibling;
    }
    var div = document.createElement("div");
    div.className = "invalid-feedback js-feedback";
    input.parentNode.insertBefore(div, input.nextSibling);
    return div;
  }

  // Ẩn thông báo lỗi cũ do server render để tránh hiện 2 lỗi cùng lúc
  function hideServerFeedback(input) {
    var el = input.nextElementSibling;
    while (el) {
      if (
        el.classList.contains("invalid-feedback") &&
        !el.classList.contains("js-feedback")
      ) {
        el.style.display = "none";
      }
      el = el.nextElementSibling;
    }
  }

  function showError(input, msg) {
    hideServerFeedback(input);
    input.classList.add("is-invalid");
    input.classList.remove("is-valid");
    feedbackOf(input).textContent = msg;
  }

  function clearError(input) {
    input.classList.remove("is-invalid");
    var fb = input.nextElementSibling;
    while (fb) {
      if (fb.classList.contains("js-feedback")) {
        fb.textContent = "";
        break;
      }
      fb = fb.nextElementSibling;
    }
  }

  function validateField(form, input, validators) {
    var value = input.value || "";
    for (var i = 0; i < validators.length; i++) {
      var msg = validators[i](value, form);
      if (msg) {
        showError(input, msg);
        return false;
      }
    }
    clearError(input);
    return true;
  }

  function attachRules(form, rules) {
    var fields = [];
    Object.keys(rules).forEach(function (id) {
      var input = form.querySelector("#" + id);
      if (input) {
        fields.push({ input: input, validators: rules[id] });
      }
    });

    fields.forEach(function (f) {
      f.input.addEventListener("blur", function () {
        f.touched = true;
        validateField(form, f.input, f.validators);
      });
      f.input.addEventListener("input", function () {
        if (f.touched || f.input.classList.contains("is-invalid")) {
          validateField(form, f.input, f.validators);
        }
        if (f.input.id === "password") {
          var confirm = fields.filter(function (x) {
            return x.input.id === "confirmPassword";
          })[0];
          if (confirm && confirm.input.value !== "") {
            validateField(form, confirm.input, confirm.validators);
          }
        }
      });
      f.input.addEventListener("change", function () {
        f.touched = true;
        validateField(form, f.input, f.validators);
      });
    });

    form.addEventListener("submit", function (e) {
      var firstInvalid = null;
      fields.forEach(function (f) {
        f.touched = true;
        if (!validateField(form, f.input, f.validators) && !firstInvalid) {
          firstInvalid = f.input;
        }
      });
      if (firstInvalid) {
        e.preventDefault();
        firstInvalid.focus();
      }
    });
  }

  // Ô nhập số lượng (giỏ hàng, chi tiết sản phẩm)
  function attachQuantity(form) {
    var input = form.querySelector('input[name="quantity"]');
    if (!input) {
      return;
    }
    function check() {
      var n = Number(input.value);
      var max = input.getAttribute("max")
        ? Number(input.getAttribute("max"))
        : null;
      if (
        input.value.trim() === "" ||
        isNaN(n) ||
        !Number.isInteger(n) ||
        n < 1
      ) {
        input.setCustomValidity("Số lượng phải là số nguyên từ 1 trở lên");
      } else if (max !== null && n > max) {
        input.setCustomValidity("Chỉ còn " + max + " sản phẩm trong kho");
      } else {
        input.setCustomValidity("");
      }
    }
    input.addEventListener("input", check);
    form.addEventListener("submit", function (e) {
      check();
      if (!input.checkValidity()) {
        e.preventDefault();
        input.reportValidity();
      }
    });
  }

  document.addEventListener("DOMContentLoaded", function () {
    Object.keys(RULES).forEach(function (formId) {
      var form = document.getElementById(formId);
      if (form) {
        attachRules(form, RULES[formId]);
      }
    });
    document.querySelectorAll("form").forEach(attachQuantity);
  });
})();
