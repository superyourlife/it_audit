import { openBlock, createBlock, withCtx, createVNode, resolveComponent, createCommentVNode, createTextVNode, toDisplayString, withDirectives, normalizeStyle, vShow, defineComponent, mergeDefaults, useAttrs, mergeProps, unref } from "vue";
import { q as initVueI18n, r as chooseImage, t as chooseVideo, v as getCurrentPages$1, w as chooseFile, x as showLoading, y as hideLoading, z as showToast, A as showModal, B as request, C as uploadFile, j as setStorageSync, h as getStorageSync, D as removeStorageSync, E as clearStorageSync, F as addInterceptor, G as switchTab, n as navigateTo, H as getLocale, k as getSystemInfoSync, I as getLaunchOptionsSync, i as index$h, J as onWindowResize, K as offWindowResize, l as createSelectorQuery, L as createCanvasContext, M as canvasToTempFilePath, N as index$w } from "./index.8cf96db8.js";
import "./view.d362bcbf.js";
import "./canvas.a9f63150.js";
import "./resize-sensor.e7233ed3.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const modal = "";
const pages = [
  {
    path: "pages/index/index"
  }
];
const globalStyle = {
  navigationStyle: "custom",
  navigationBarTextStyle: "black",
  navigationBarTitleText: "uni-app",
  navigationBarBackgroundColor: "#F8F8F8",
  backgroundColor: "#F8F8F8"
};
const easycom = {
  autoscan: true,
  custom: {}
};
const t = {
  pages,
  globalStyle,
  easycom
};
function n(e) {
  return e && e.__esModule && Object.prototype.hasOwnProperty.call(e, "default") ? e.default : e;
}
function s(e, t2, n2) {
  return e(n2 = { path: t2, exports: {}, require: function(e2, t3) {
    return function() {
      throw new Error("Dynamic requires are not currently supported by @rollup/plugin-commonjs");
    }(null == t3 && n2.path);
  } }, n2.exports), n2.exports;
}
var o = s(function(e, t2) {
  var n2;
  e.exports = (n2 = n2 || function(e2, t3) {
    var n3 = Object.create || function() {
      function e3() {
      }
      return function(t4) {
        var n4;
        return e3.prototype = t4, n4 = new e3(), e3.prototype = null, n4;
      };
    }(), s2 = {}, o2 = s2.lib = {}, r2 = o2.Base = { extend: function(e3) {
      var t4 = n3(this);
      return e3 && t4.mixIn(e3), t4.hasOwnProperty("init") && this.init !== t4.init || (t4.init = function() {
        t4.$super.init.apply(this, arguments);
      }), t4.init.prototype = t4, t4.$super = this, t4;
    }, create: function() {
      var e3 = this.extend();
      return e3.init.apply(e3, arguments), e3;
    }, init: function() {
    }, mixIn: function(e3) {
      for (var t4 in e3)
        e3.hasOwnProperty(t4) && (this[t4] = e3[t4]);
      e3.hasOwnProperty("toString") && (this.toString = e3.toString);
    }, clone: function() {
      return this.init.prototype.extend(this);
    } }, i2 = o2.WordArray = r2.extend({ init: function(e3, n4) {
      e3 = this.words = e3 || [], this.sigBytes = n4 != t3 ? n4 : 4 * e3.length;
    }, toString: function(e3) {
      return (e3 || c2).stringify(this);
    }, concat: function(e3) {
      var t4 = this.words, n4 = e3.words, s3 = this.sigBytes, o3 = e3.sigBytes;
      if (this.clamp(), s3 % 4)
        for (var r3 = 0; r3 < o3; r3++) {
          var i3 = n4[r3 >>> 2] >>> 24 - r3 % 4 * 8 & 255;
          t4[s3 + r3 >>> 2] |= i3 << 24 - (s3 + r3) % 4 * 8;
        }
      else
        for (r3 = 0; r3 < o3; r3 += 4)
          t4[s3 + r3 >>> 2] = n4[r3 >>> 2];
      return this.sigBytes += o3, this;
    }, clamp: function() {
      var t4 = this.words, n4 = this.sigBytes;
      t4[n4 >>> 2] &= 4294967295 << 32 - n4 % 4 * 8, t4.length = e2.ceil(n4 / 4);
    }, clone: function() {
      var e3 = r2.clone.call(this);
      return e3.words = this.words.slice(0), e3;
    }, random: function(t4) {
      for (var n4, s3 = [], o3 = function(t5) {
        t5 = t5;
        var n5 = 987654321, s4 = 4294967295;
        return function() {
          var o4 = ((n5 = 36969 * (65535 & n5) + (n5 >> 16) & s4) << 16) + (t5 = 18e3 * (65535 & t5) + (t5 >> 16) & s4) & s4;
          return o4 /= 4294967296, (o4 += 0.5) * (e2.random() > 0.5 ? 1 : -1);
        };
      }, r3 = 0; r3 < t4; r3 += 4) {
        var a3 = o3(4294967296 * (n4 || e2.random()));
        n4 = 987654071 * a3(), s3.push(4294967296 * a3() | 0);
      }
      return new i2.init(s3, t4);
    } }), a2 = s2.enc = {}, c2 = a2.Hex = { stringify: function(e3) {
      for (var t4 = e3.words, n4 = e3.sigBytes, s3 = [], o3 = 0; o3 < n4; o3++) {
        var r3 = t4[o3 >>> 2] >>> 24 - o3 % 4 * 8 & 255;
        s3.push((r3 >>> 4).toString(16)), s3.push((15 & r3).toString(16));
      }
      return s3.join("");
    }, parse: function(e3) {
      for (var t4 = e3.length, n4 = [], s3 = 0; s3 < t4; s3 += 2)
        n4[s3 >>> 3] |= parseInt(e3.substr(s3, 2), 16) << 24 - s3 % 8 * 4;
      return new i2.init(n4, t4 / 2);
    } }, u2 = a2.Latin1 = { stringify: function(e3) {
      for (var t4 = e3.words, n4 = e3.sigBytes, s3 = [], o3 = 0; o3 < n4; o3++) {
        var r3 = t4[o3 >>> 2] >>> 24 - o3 % 4 * 8 & 255;
        s3.push(String.fromCharCode(r3));
      }
      return s3.join("");
    }, parse: function(e3) {
      for (var t4 = e3.length, n4 = [], s3 = 0; s3 < t4; s3++)
        n4[s3 >>> 2] |= (255 & e3.charCodeAt(s3)) << 24 - s3 % 4 * 8;
      return new i2.init(n4, t4);
    } }, l2 = a2.Utf8 = { stringify: function(e3) {
      try {
        return decodeURIComponent(escape(u2.stringify(e3)));
      } catch (e4) {
        throw new Error("Malformed UTF-8 data");
      }
    }, parse: function(e3) {
      return u2.parse(unescape(encodeURIComponent(e3)));
    } }, h2 = o2.BufferedBlockAlgorithm = r2.extend({ reset: function() {
      this._data = new i2.init(), this._nDataBytes = 0;
    }, _append: function(e3) {
      "string" == typeof e3 && (e3 = l2.parse(e3)), this._data.concat(e3), this._nDataBytes += e3.sigBytes;
    }, _process: function(t4) {
      var n4 = this._data, s3 = n4.words, o3 = n4.sigBytes, r3 = this.blockSize, a3 = o3 / (4 * r3), c3 = (a3 = t4 ? e2.ceil(a3) : e2.max((0 | a3) - this._minBufferSize, 0)) * r3, u3 = e2.min(4 * c3, o3);
      if (c3) {
        for (var l3 = 0; l3 < c3; l3 += r3)
          this._doProcessBlock(s3, l3);
        var h3 = s3.splice(0, c3);
        n4.sigBytes -= u3;
      }
      return new i2.init(h3, u3);
    }, clone: function() {
      var e3 = r2.clone.call(this);
      return e3._data = this._data.clone(), e3;
    }, _minBufferSize: 0 });
    o2.Hasher = h2.extend({ cfg: r2.extend(), init: function(e3) {
      this.cfg = this.cfg.extend(e3), this.reset();
    }, reset: function() {
      h2.reset.call(this), this._doReset();
    }, update: function(e3) {
      return this._append(e3), this._process(), this;
    }, finalize: function(e3) {
      return e3 && this._append(e3), this._doFinalize();
    }, blockSize: 16, _createHelper: function(e3) {
      return function(t4, n4) {
        return new e3.init(n4).finalize(t4);
      };
    }, _createHmacHelper: function(e3) {
      return function(t4, n4) {
        return new d2.HMAC.init(e3, n4).finalize(t4);
      };
    } });
    var d2 = s2.algo = {};
    return s2;
  }(Math), n2);
}), r = (s(function(e, t2) {
  var n2;
  e.exports = (n2 = o, function(e2) {
    var t3 = n2, s2 = t3.lib, o2 = s2.WordArray, r2 = s2.Hasher, i2 = t3.algo, a2 = [];
    !function() {
      for (var t4 = 0; t4 < 64; t4++)
        a2[t4] = 4294967296 * e2.abs(e2.sin(t4 + 1)) | 0;
    }();
    var c2 = i2.MD5 = r2.extend({ _doReset: function() {
      this._hash = new o2.init([1732584193, 4023233417, 2562383102, 271733878]);
    }, _doProcessBlock: function(e3, t4) {
      for (var n3 = 0; n3 < 16; n3++) {
        var s3 = t4 + n3, o3 = e3[s3];
        e3[s3] = 16711935 & (o3 << 8 | o3 >>> 24) | 4278255360 & (o3 << 24 | o3 >>> 8);
      }
      var r3 = this._hash.words, i3 = e3[t4 + 0], c3 = e3[t4 + 1], f2 = e3[t4 + 2], g2 = e3[t4 + 3], p = e3[t4 + 4], m2 = e3[t4 + 5], y2 = e3[t4 + 6], _2 = e3[t4 + 7], w2 = e3[t4 + 8], k2 = e3[t4 + 9], T2 = e3[t4 + 10], S2 = e3[t4 + 11], v2 = e3[t4 + 12], A2 = e3[t4 + 13], P2 = e3[t4 + 14], I2 = e3[t4 + 15], b2 = r3[0], O2 = r3[1], C2 = r3[2], E2 = r3[3];
      b2 = u2(b2, O2, C2, E2, i3, 7, a2[0]), E2 = u2(E2, b2, O2, C2, c3, 12, a2[1]), C2 = u2(C2, E2, b2, O2, f2, 17, a2[2]), O2 = u2(O2, C2, E2, b2, g2, 22, a2[3]), b2 = u2(b2, O2, C2, E2, p, 7, a2[4]), E2 = u2(E2, b2, O2, C2, m2, 12, a2[5]), C2 = u2(C2, E2, b2, O2, y2, 17, a2[6]), O2 = u2(O2, C2, E2, b2, _2, 22, a2[7]), b2 = u2(b2, O2, C2, E2, w2, 7, a2[8]), E2 = u2(E2, b2, O2, C2, k2, 12, a2[9]), C2 = u2(C2, E2, b2, O2, T2, 17, a2[10]), O2 = u2(O2, C2, E2, b2, S2, 22, a2[11]), b2 = u2(b2, O2, C2, E2, v2, 7, a2[12]), E2 = u2(E2, b2, O2, C2, A2, 12, a2[13]), C2 = u2(C2, E2, b2, O2, P2, 17, a2[14]), b2 = l2(b2, O2 = u2(O2, C2, E2, b2, I2, 22, a2[15]), C2, E2, c3, 5, a2[16]), E2 = l2(E2, b2, O2, C2, y2, 9, a2[17]), C2 = l2(C2, E2, b2, O2, S2, 14, a2[18]), O2 = l2(O2, C2, E2, b2, i3, 20, a2[19]), b2 = l2(b2, O2, C2, E2, m2, 5, a2[20]), E2 = l2(E2, b2, O2, C2, T2, 9, a2[21]), C2 = l2(C2, E2, b2, O2, I2, 14, a2[22]), O2 = l2(O2, C2, E2, b2, p, 20, a2[23]), b2 = l2(b2, O2, C2, E2, k2, 5, a2[24]), E2 = l2(E2, b2, O2, C2, P2, 9, a2[25]), C2 = l2(C2, E2, b2, O2, g2, 14, a2[26]), O2 = l2(O2, C2, E2, b2, w2, 20, a2[27]), b2 = l2(b2, O2, C2, E2, A2, 5, a2[28]), E2 = l2(E2, b2, O2, C2, f2, 9, a2[29]), C2 = l2(C2, E2, b2, O2, _2, 14, a2[30]), b2 = h2(b2, O2 = l2(O2, C2, E2, b2, v2, 20, a2[31]), C2, E2, m2, 4, a2[32]), E2 = h2(E2, b2, O2, C2, w2, 11, a2[33]), C2 = h2(C2, E2, b2, O2, S2, 16, a2[34]), O2 = h2(O2, C2, E2, b2, P2, 23, a2[35]), b2 = h2(b2, O2, C2, E2, c3, 4, a2[36]), E2 = h2(E2, b2, O2, C2, p, 11, a2[37]), C2 = h2(C2, E2, b2, O2, _2, 16, a2[38]), O2 = h2(O2, C2, E2, b2, T2, 23, a2[39]), b2 = h2(b2, O2, C2, E2, A2, 4, a2[40]), E2 = h2(E2, b2, O2, C2, i3, 11, a2[41]), C2 = h2(C2, E2, b2, O2, g2, 16, a2[42]), O2 = h2(O2, C2, E2, b2, y2, 23, a2[43]), b2 = h2(b2, O2, C2, E2, k2, 4, a2[44]), E2 = h2(E2, b2, O2, C2, v2, 11, a2[45]), C2 = h2(C2, E2, b2, O2, I2, 16, a2[46]), b2 = d2(b2, O2 = h2(O2, C2, E2, b2, f2, 23, a2[47]), C2, E2, i3, 6, a2[48]), E2 = d2(E2, b2, O2, C2, _2, 10, a2[49]), C2 = d2(C2, E2, b2, O2, P2, 15, a2[50]), O2 = d2(O2, C2, E2, b2, m2, 21, a2[51]), b2 = d2(b2, O2, C2, E2, v2, 6, a2[52]), E2 = d2(E2, b2, O2, C2, g2, 10, a2[53]), C2 = d2(C2, E2, b2, O2, T2, 15, a2[54]), O2 = d2(O2, C2, E2, b2, c3, 21, a2[55]), b2 = d2(b2, O2, C2, E2, w2, 6, a2[56]), E2 = d2(E2, b2, O2, C2, I2, 10, a2[57]), C2 = d2(C2, E2, b2, O2, y2, 15, a2[58]), O2 = d2(O2, C2, E2, b2, A2, 21, a2[59]), b2 = d2(b2, O2, C2, E2, p, 6, a2[60]), E2 = d2(E2, b2, O2, C2, S2, 10, a2[61]), C2 = d2(C2, E2, b2, O2, f2, 15, a2[62]), O2 = d2(O2, C2, E2, b2, k2, 21, a2[63]), r3[0] = r3[0] + b2 | 0, r3[1] = r3[1] + O2 | 0, r3[2] = r3[2] + C2 | 0, r3[3] = r3[3] + E2 | 0;
    }, _doFinalize: function() {
      var t4 = this._data, n3 = t4.words, s3 = 8 * this._nDataBytes, o3 = 8 * t4.sigBytes;
      n3[o3 >>> 5] |= 128 << 24 - o3 % 32;
      var r3 = e2.floor(s3 / 4294967296), i3 = s3;
      n3[15 + (o3 + 64 >>> 9 << 4)] = 16711935 & (r3 << 8 | r3 >>> 24) | 4278255360 & (r3 << 24 | r3 >>> 8), n3[14 + (o3 + 64 >>> 9 << 4)] = 16711935 & (i3 << 8 | i3 >>> 24) | 4278255360 & (i3 << 24 | i3 >>> 8), t4.sigBytes = 4 * (n3.length + 1), this._process();
      for (var a3 = this._hash, c3 = a3.words, u3 = 0; u3 < 4; u3++) {
        var l3 = c3[u3];
        c3[u3] = 16711935 & (l3 << 8 | l3 >>> 24) | 4278255360 & (l3 << 24 | l3 >>> 8);
      }
      return a3;
    }, clone: function() {
      var e3 = r2.clone.call(this);
      return e3._hash = this._hash.clone(), e3;
    } });
    function u2(e3, t4, n3, s3, o3, r3, i3) {
      var a3 = e3 + (t4 & n3 | ~t4 & s3) + o3 + i3;
      return (a3 << r3 | a3 >>> 32 - r3) + t4;
    }
    function l2(e3, t4, n3, s3, o3, r3, i3) {
      var a3 = e3 + (t4 & s3 | n3 & ~s3) + o3 + i3;
      return (a3 << r3 | a3 >>> 32 - r3) + t4;
    }
    function h2(e3, t4, n3, s3, o3, r3, i3) {
      var a3 = e3 + (t4 ^ n3 ^ s3) + o3 + i3;
      return (a3 << r3 | a3 >>> 32 - r3) + t4;
    }
    function d2(e3, t4, n3, s3, o3, r3, i3) {
      var a3 = e3 + (n3 ^ (t4 | ~s3)) + o3 + i3;
      return (a3 << r3 | a3 >>> 32 - r3) + t4;
    }
    t3.MD5 = r2._createHelper(c2), t3.HmacMD5 = r2._createHmacHelper(c2);
  }(Math), n2.MD5);
}), s(function(e, t2) {
  var n2, s2, r2;
  e.exports = (s2 = (n2 = o).lib.Base, r2 = n2.enc.Utf8, void (n2.algo.HMAC = s2.extend({ init: function(e2, t3) {
    e2 = this._hasher = new e2.init(), "string" == typeof t3 && (t3 = r2.parse(t3));
    var n3 = e2.blockSize, s3 = 4 * n3;
    t3.sigBytes > s3 && (t3 = e2.finalize(t3)), t3.clamp();
    for (var o2 = this._oKey = t3.clone(), i2 = this._iKey = t3.clone(), a2 = o2.words, c2 = i2.words, u2 = 0; u2 < n3; u2++)
      a2[u2] ^= 1549556828, c2[u2] ^= 909522486;
    o2.sigBytes = i2.sigBytes = s3, this.reset();
  }, reset: function() {
    var e2 = this._hasher;
    e2.reset(), e2.update(this._iKey);
  }, update: function(e2) {
    return this._hasher.update(e2), this;
  }, finalize: function(e2) {
    var t3 = this._hasher, n3 = t3.finalize(e2);
    return t3.reset(), t3.finalize(this._oKey.clone().concat(n3));
  } })));
}), s(function(e, t2) {
  e.exports = o.HmacMD5;
}));
const i = "FUNCTION", a = "OBJECT", c = "CLIENT_DB";
function u(e) {
  return Object.prototype.toString.call(e).slice(8, -1).toLowerCase();
}
function l(e) {
  return "object" === u(e);
}
function h(e) {
  return e && "string" == typeof e ? JSON.parse(e) : e;
}
const d = "development" === { "NODE_ENV": "production", "UNI_CLOUD_PROVIDER": "" }.NODE_ENV, f = { "NODE_ENV": "production", "UNI_CLOUD_PROVIDER": "" }.UNI_PLATFORM;
let g;
switch (f) {
  case "h5":
    g = "web";
    break;
  case "app-plus":
    g = "app";
    break;
  default:
    g = f;
}
h({ "NODE_ENV": "production", "UNI_CLOUD_PROVIDER": "" }.UNICLOUD_DEBUG);
const m = h({ "NODE_ENV": "production", "UNI_CLOUD_PROVIDER": "" }.UNI_CLOUD_PROVIDER), y = { "NODE_ENV": "production", "UNI_CLOUD_PROVIDER": "" }.RUN_BY_HBUILDERX;
let _ = "";
try {
  _ = { "NODE_ENV": "production", "UNI_CLOUD_PROVIDER": "" }.UNI_APP_ID || "";
} catch (e) {
}
let w = {};
function k(e, t2 = {}) {
  var n2, s2;
  return n2 = w, s2 = e, Object.prototype.hasOwnProperty.call(n2, s2) || (w[e] = t2), w[e];
}
"app" === g && (w = uni._globalUniCloudObj ? uni._globalUniCloudObj : uni._globalUniCloudObj = {});
const T = ["invoke", "success", "fail", "complete"], S = k("_globalUniCloudInterceptor");
function v(e, t2) {
  S[e] || (S[e] = {}), l(t2) && Object.keys(t2).forEach((n2) => {
    T.indexOf(n2) > -1 && function(e2, t3, n3) {
      let s2 = S[e2][t3];
      s2 || (s2 = S[e2][t3] = []), -1 === s2.indexOf(n3) && "function" == typeof n3 && s2.push(n3);
    }(e, n2, t2[n2]);
  });
}
function A(e, t2) {
  S[e] || (S[e] = {}), l(t2) ? Object.keys(t2).forEach((n2) => {
    T.indexOf(n2) > -1 && function(e2, t3, n3) {
      const s2 = S[e2][t3];
      if (!s2)
        return;
      const o2 = s2.indexOf(n3);
      o2 > -1 && s2.splice(o2, 1);
    }(e, n2, t2[n2]);
  }) : delete S[e];
}
function P(e, t2) {
  return e && 0 !== e.length ? e.reduce((e2, n2) => e2.then(() => n2(t2)), Promise.resolve()) : Promise.resolve();
}
function I(e, t2) {
  return S[e] && S[e][t2] || [];
}
const b = k("_globalUniCloudListener"), O = "response", C = "needLogin", E = "refreshToken", R = "clientdb", U = "cloudfunction", x = "cloudobject";
function L(e) {
  return b[e] || (b[e] = []), b[e];
}
function D(e, t2) {
  const n2 = L(e);
  n2.includes(t2) || n2.push(t2);
}
function N(e, t2) {
  const n2 = L(e), s2 = n2.indexOf(t2);
  -1 !== s2 && n2.splice(s2, 1);
}
function q(e, t2) {
  const n2 = L(e);
  for (let e2 = 0; e2 < n2.length; e2++) {
    (0, n2[e2])(t2);
  }
}
function F(e, t2) {
  return t2 ? function(n2) {
    let s2 = false;
    if ("callFunction" === t2) {
      const e2 = n2 && n2.type || i;
      s2 = e2 !== i;
    }
    const o2 = "callFunction" === t2 && !s2;
    let r2;
    r2 = this.isReady ? Promise.resolve() : this.initUniCloud, n2 = n2 || {};
    const a2 = r2.then(() => s2 ? Promise.resolve() : P(I(t2, "invoke"), n2)).then(() => e.call(this, n2)).then((e2) => s2 ? Promise.resolve(e2) : P(I(t2, "success"), e2).then(() => P(I(t2, "complete"), e2)).then(() => (o2 && q(O, { type: U, content: e2 }), Promise.resolve(e2))), (e2) => s2 ? Promise.reject(e2) : P(I(t2, "fail"), e2).then(() => P(I(t2, "complete"), e2)).then(() => (q(O, { type: U, content: e2 }), Promise.reject(e2))));
    if (!(n2.success || n2.fail || n2.complete))
      return a2;
    a2.then((e2) => {
      n2.success && n2.success(e2), n2.complete && n2.complete(e2), o2 && q(O, { type: U, content: e2 });
    }, (e2) => {
      n2.fail && n2.fail(e2), n2.complete && n2.complete(e2), o2 && q(O, { type: U, content: e2 });
    });
  } : function(t3) {
    if (!((t3 = t3 || {}).success || t3.fail || t3.complete))
      return e.call(this, t3);
    e.call(this, t3).then((e2) => {
      t3.success && t3.success(e2), t3.complete && t3.complete(e2);
    }, (e2) => {
      t3.fail && t3.fail(e2), t3.complete && t3.complete(e2);
    });
  };
}
class M extends Error {
  constructor(e) {
    super(e.message), this.errMsg = e.message || "", this.errCode = this.code = e.code || "SYSTEM_ERROR", this.requestId = e.requestId;
  }
}
function $() {
  let e, t2;
  try {
    if (getLaunchOptionsSync) {
      if (getLaunchOptionsSync.toString().indexOf("not yet implemented") > -1)
        return;
      const { scene: n2, channel: s2 } = getLaunchOptionsSync();
      e = s2, t2 = n2;
    }
  } catch (e2) {
  }
  return { channel: e, scene: t2 };
}
let j;
function K() {
  const e = getLocale && getLocale() || "en";
  if (j)
    return { ...j, locale: e, LOCALE: e };
  const t2 = getSystemInfoSync(), { deviceId: n2, osName: s2, uniPlatform: o2, appId: r2 } = t2, i2 = ["pixelRatio", "brand", "model", "system", "language", "version", "platform", "host", "SDKVersion", "swanNativeVersion", "app", "AppPlatform", "fontSizeSetting"];
  for (let e2 = 0; e2 < i2.length; e2++) {
    delete t2[i2[e2]];
  }
  return j = { PLATFORM: o2, OS: s2, APPID: r2, DEVICEID: n2, ...$(), ...t2 }, { ...j, locale: e, LOCALE: e };
}
var B = { sign: function(e, t2) {
  let n2 = "";
  return Object.keys(e).sort().forEach(function(t3) {
    e[t3] && (n2 = n2 + "&" + t3 + "=" + e[t3]);
  }), n2 = n2.slice(1), r(n2, t2).toString();
}, wrappedRequest: function(e, t2) {
  return new Promise((n2, s2) => {
    t2(Object.assign(e, { complete(e2) {
      e2 || (e2 = {});
      const t3 = e2.data && e2.data.header && e2.data.header["x-serverless-request-id"] || e2.header && e2.header["request-id"];
      if (!e2.statusCode || e2.statusCode >= 400)
        return s2(new M({ code: "SYS_ERR", message: e2.errMsg || "request:fail", requestId: t3 }));
      const o2 = e2.data;
      if (o2.error)
        return s2(new M({ code: o2.error.code, message: o2.error.message, requestId: t3 }));
      o2.result = o2.data, o2.requestId = t3, delete o2.data, n2(o2);
    } }));
  });
} };
var H = { request: (e) => request(e), uploadFile: (e) => uploadFile(e), setStorageSync: (e, t2) => setStorageSync(e, t2), getStorageSync: (e) => getStorageSync(e), removeStorageSync: (e) => removeStorageSync(e), clearStorageSync: () => clearStorageSync() }, W = { "uniCloud.init.paramRequired": "{param} required", "uniCloud.uploadFile.fileError": "filePath should be instance of File" };
const { t: z } = initVueI18n({ "zh-Hans": { "uniCloud.init.paramRequired": "缺少参数：{param}", "uniCloud.uploadFile.fileError": "filePath应为File对象" }, "zh-Hant": { "uniCloud.init.paramRequired": "缺少参数：{param}", "uniCloud.uploadFile.fileError": "filePath应为File对象" }, en: W, fr: { "uniCloud.init.paramRequired": "{param} required", "uniCloud.uploadFile.fileError": "filePath should be instance of File" }, es: { "uniCloud.init.paramRequired": "{param} required", "uniCloud.uploadFile.fileError": "filePath should be instance of File" }, ja: W }, "zh-Hans");
var V = class {
  constructor(e) {
    ["spaceId", "clientSecret"].forEach((t2) => {
      if (!Object.prototype.hasOwnProperty.call(e, t2))
        throw new Error(z("uniCloud.init.paramRequired", { param: t2 }));
    }), this.config = Object.assign({}, { endpoint: "https://api.bspapp.com" }, e), this.config.provider = "aliyun", this.config.requestUrl = this.config.endpoint + "/client", this.config.envType = this.config.envType || "public", this.config.accessTokenKey = "access_token_" + this.config.spaceId, this.adapter = H, this._getAccessTokenPromise = null, this._getAccessTokenPromiseStatus = null;
  }
  get hasAccessToken() {
    return !!this.accessToken;
  }
  setAccessToken(e) {
    this.accessToken = e;
  }
  requestWrapped(e) {
    return B.wrappedRequest(e, this.adapter.request);
  }
  requestAuth(e) {
    return this.requestWrapped(e);
  }
  request(e, t2) {
    return Promise.resolve().then(() => this.hasAccessToken ? t2 ? this.requestWrapped(e) : this.requestWrapped(e).catch((t3) => new Promise((e2, n2) => {
      !t3 || "GATEWAY_INVALID_TOKEN" !== t3.code && "InvalidParameter.InvalidToken" !== t3.code ? n2(t3) : e2();
    }).then(() => this.getAccessToken()).then(() => {
      const t4 = this.rebuildRequest(e);
      return this.request(t4, true);
    })) : this.getAccessToken().then(() => {
      const t3 = this.rebuildRequest(e);
      return this.request(t3, true);
    }));
  }
  rebuildRequest(e) {
    const t2 = Object.assign({}, e);
    return t2.data.token = this.accessToken, t2.header["x-basement-token"] = this.accessToken, t2.header["x-serverless-sign"] = B.sign(t2.data, this.config.clientSecret), t2;
  }
  setupRequest(e, t2) {
    const n2 = Object.assign({}, e, { spaceId: this.config.spaceId, timestamp: Date.now() }), s2 = { "Content-Type": "application/json" };
    return "auth" !== t2 && (n2.token = this.accessToken, s2["x-basement-token"] = this.accessToken), s2["x-serverless-sign"] = B.sign(n2, this.config.clientSecret), { url: this.config.requestUrl, method: "POST", data: n2, dataType: "json", header: s2 };
  }
  getAccessToken() {
    if ("pending" === this._getAccessTokenPromiseStatus)
      return this._getAccessTokenPromise;
    this._getAccessTokenPromiseStatus = "pending";
    return this._getAccessTokenPromise = this.requestAuth(this.setupRequest({ method: "serverless.auth.user.anonymousAuthorize", params: "{}" }, "auth")).then((e) => new Promise((t2, n2) => {
      e.result && e.result.accessToken ? (this.setAccessToken(e.result.accessToken), this._getAccessTokenPromiseStatus = "fulfilled", t2(this.accessToken)) : (this._getAccessTokenPromiseStatus = "rejected", n2(new M({ code: "AUTH_FAILED", message: "获取accessToken失败" })));
    }), (e) => (this._getAccessTokenPromiseStatus = "rejected", Promise.reject(e))), this._getAccessTokenPromise;
  }
  authorize() {
    this.getAccessToken();
  }
  callFunction(e) {
    const t2 = { method: "serverless.function.runtime.invoke", params: JSON.stringify({ functionTarget: e.name, functionArgs: e.data || {} }) };
    return this.request(this.setupRequest(t2));
  }
  getOSSUploadOptionsFromPath(e) {
    const t2 = { method: "serverless.file.resource.generateProximalSign", params: JSON.stringify(e) };
    return this.request(this.setupRequest(t2));
  }
  uploadFileToOSS({ url: e, formData: t2, name: n2, filePath: s2, fileType: o2, onUploadProgress: r2 }) {
    return new Promise((i2, a2) => {
      const c2 = this.adapter.uploadFile({ url: e, formData: t2, name: n2, filePath: s2, fileType: o2, header: { "X-OSS-server-side-encrpytion": "AES256" }, success(e2) {
        e2 && e2.statusCode < 400 ? i2(e2) : a2(new M({ code: "UPLOAD_FAILED", message: "文件上传失败" }));
      }, fail(e2) {
        a2(new M({ code: e2.code || "UPLOAD_FAILED", message: e2.message || e2.errMsg || "文件上传失败" }));
      } });
      "function" == typeof r2 && c2 && "function" == typeof c2.onProgressUpdate && c2.onProgressUpdate((e2) => {
        r2({ loaded: e2.totalBytesSent, total: e2.totalBytesExpectedToSend });
      });
    });
  }
  reportOSSUpload(e) {
    const t2 = { method: "serverless.file.resource.report", params: JSON.stringify(e) };
    return this.request(this.setupRequest(t2));
  }
  uploadFile({ filePath: e, cloudPath: t2, fileType: n2 = "image", onUploadProgress: s2, config: o2 }) {
    if ("string" !== u(t2))
      throw new M({ code: "INVALID_PARAM", message: "cloudPath必须为字符串类型" });
    if (!(t2 = t2.trim()))
      throw new M({ code: "CLOUDPATH_REQUIRED", message: "cloudPath不可为空" });
    if (/:\/\//.test(t2))
      throw new M({ code: "INVALID_PARAM", message: "cloudPath不合法" });
    const r2 = o2 && o2.envType || this.config.envType;
    let i2, a2;
    return this.getOSSUploadOptionsFromPath({ env: r2, filename: t2 }).then((t3) => {
      const o3 = t3.result;
      i2 = o3.id, a2 = "https://" + o3.cdnDomain + "/" + o3.ossPath;
      const r3 = { url: "https://" + o3.host, formData: { "Cache-Control": "max-age=2592000", "Content-Disposition": "attachment", OSSAccessKeyId: o3.accessKeyId, Signature: o3.signature, host: o3.host, id: i2, key: o3.ossPath, policy: o3.policy, success_action_status: 200 }, fileName: "file", name: "file", filePath: e, fileType: n2 };
      return this.uploadFileToOSS(Object.assign({}, r3, { onUploadProgress: s2 }));
    }).then(() => this.reportOSSUpload({ id: i2 })).then((t3) => new Promise((n3, s3) => {
      t3.success ? n3({ success: true, filePath: e, fileID: a2 }) : s3(new M({ code: "UPLOAD_FAILED", message: "文件上传失败" }));
    }));
  }
  deleteFile({ fileList: e }) {
    const t2 = { method: "serverless.file.resource.delete", params: JSON.stringify({ id: e[0] }) };
    return this.request(this.setupRequest(t2));
  }
  getTempFileURL({ fileList: e } = {}) {
    return new Promise((t2, n2) => {
      Array.isArray(e) && 0 !== e.length || n2(new M({ code: "INVALID_PARAM", message: "fileList的元素必须是非空的字符串" })), t2({ fileList: e.map((e2) => ({ fileID: e2, tempFileURL: e2 })) });
    });
  }
};
var J = { init(e) {
  const t2 = new V(e), n2 = { signInAnonymously: function() {
    return t2.authorize();
  }, getLoginState: function() {
    return Promise.resolve(false);
  } };
  return t2.auth = function() {
    return n2;
  }, t2.customAuth = t2.auth, t2;
} };
const Y = "undefined" != typeof location && "http:" === location.protocol ? "http:" : "https:";
var X;
!function(e) {
  e.local = "local", e.none = "none", e.session = "session";
}(X || (X = {}));
var G = function() {
};
const Q = () => {
  let e;
  if (!Promise) {
    e = () => {
    }, e.promise = {};
    const t3 = () => {
      throw new M({ message: 'Your Node runtime does support ES6 Promises. Set "global.Promise" to your preferred implementation of promises.' });
    };
    return Object.defineProperty(e.promise, "then", { get: t3 }), Object.defineProperty(e.promise, "catch", { get: t3 }), e;
  }
  const t2 = new Promise((t3, n2) => {
    e = (e2, s2) => e2 ? n2(e2) : t3(s2);
  });
  return e.promise = t2, e;
};
function Z(e) {
  return void 0 === e;
}
function ee(e) {
  return "[object Null]" === Object.prototype.toString.call(e);
}
var te;
function ne(e) {
  const t2 = (n2 = e, "[object Array]" === Object.prototype.toString.call(n2) ? e : [e]);
  var n2;
  for (const e2 of t2) {
    const { isMatch: t3, genAdapter: n3, runtime: s2 } = e2;
    if (t3())
      return { adapter: n3(), runtime: s2 };
  }
}
!function(e) {
  e.WEB = "web", e.WX_MP = "wx_mp";
}(te || (te = {}));
const se = { adapter: null, runtime: void 0 }, oe = ["anonymousUuidKey"];
class re extends G {
  constructor() {
    super(), se.adapter.root.tcbObject || (se.adapter.root.tcbObject = {});
  }
  setItem(e, t2) {
    se.adapter.root.tcbObject[e] = t2;
  }
  getItem(e) {
    return se.adapter.root.tcbObject[e];
  }
  removeItem(e) {
    delete se.adapter.root.tcbObject[e];
  }
  clear() {
    delete se.adapter.root.tcbObject;
  }
}
function ie(e, t2) {
  switch (e) {
    case "local":
      return t2.localStorage || new re();
    case "none":
      return new re();
    default:
      return t2.sessionStorage || new re();
  }
}
class ae {
  constructor(e) {
    if (!this._storage) {
      this._persistence = se.adapter.primaryStorage || e.persistence, this._storage = ie(this._persistence, se.adapter);
      const t2 = `access_token_${e.env}`, n2 = `access_token_expire_${e.env}`, s2 = `refresh_token_${e.env}`, o2 = `anonymous_uuid_${e.env}`, r2 = `login_type_${e.env}`, i2 = `user_info_${e.env}`;
      this.keys = { accessTokenKey: t2, accessTokenExpireKey: n2, refreshTokenKey: s2, anonymousUuidKey: o2, loginTypeKey: r2, userInfoKey: i2 };
    }
  }
  updatePersistence(e) {
    if (e === this._persistence)
      return;
    const t2 = "local" === this._persistence;
    this._persistence = e;
    const n2 = ie(e, se.adapter);
    for (const e2 in this.keys) {
      const s2 = this.keys[e2];
      if (t2 && oe.includes(e2))
        continue;
      const o2 = this._storage.getItem(s2);
      Z(o2) || ee(o2) || (n2.setItem(s2, o2), this._storage.removeItem(s2));
    }
    this._storage = n2;
  }
  setStore(e, t2, n2) {
    if (!this._storage)
      return;
    const s2 = { version: n2 || "localCachev1", content: t2 }, o2 = JSON.stringify(s2);
    try {
      this._storage.setItem(e, o2);
    } catch (e2) {
      throw e2;
    }
  }
  getStore(e, t2) {
    try {
      if (!this._storage)
        return;
    } catch (e2) {
      return "";
    }
    t2 = t2 || "localCachev1";
    const n2 = this._storage.getItem(e);
    if (!n2)
      return "";
    if (n2.indexOf(t2) >= 0) {
      return JSON.parse(n2).content;
    }
    return "";
  }
  removeStore(e) {
    this._storage.removeItem(e);
  }
}
const ce = {}, ue = {};
function le(e) {
  return ce[e];
}
class he {
  constructor(e, t2) {
    this.data = t2 || null, this.name = e;
  }
}
class de extends he {
  constructor(e, t2) {
    super("error", { error: e, data: t2 }), this.error = e;
  }
}
const fe = new class {
  constructor() {
    this._listeners = {};
  }
  on(e, t2) {
    return function(e2, t3, n2) {
      n2[e2] = n2[e2] || [], n2[e2].push(t3);
    }(e, t2, this._listeners), this;
  }
  off(e, t2) {
    return function(e2, t3, n2) {
      if (n2 && n2[e2]) {
        const s2 = n2[e2].indexOf(t3);
        -1 !== s2 && n2[e2].splice(s2, 1);
      }
    }(e, t2, this._listeners), this;
  }
  fire(e, t2) {
    if (e instanceof de)
      return console.error(e.error), this;
    const n2 = "string" == typeof e ? new he(e, t2 || {}) : e;
    const s2 = n2.name;
    if (this._listens(s2)) {
      n2.target = this;
      const e2 = this._listeners[s2] ? [...this._listeners[s2]] : [];
      for (const t3 of e2)
        t3.call(this, n2);
    }
    return this;
  }
  _listens(e) {
    return this._listeners[e] && this._listeners[e].length > 0;
  }
}();
function ge(e, t2) {
  fe.on(e, t2);
}
function pe(e, t2 = {}) {
  fe.fire(e, t2);
}
function me(e, t2) {
  fe.off(e, t2);
}
const ye = "loginStateChanged", _e = "loginStateExpire", we = "loginTypeChanged", ke = "anonymousConverted", Te = "refreshAccessToken";
var Se;
!function(e) {
  e.ANONYMOUS = "ANONYMOUS", e.WECHAT = "WECHAT", e.WECHAT_PUBLIC = "WECHAT-PUBLIC", e.WECHAT_OPEN = "WECHAT-OPEN", e.CUSTOM = "CUSTOM", e.EMAIL = "EMAIL", e.USERNAME = "USERNAME", e.NULL = "NULL";
}(Se || (Se = {}));
const ve = ["auth.getJwt", "auth.logout", "auth.signInWithTicket", "auth.signInAnonymously", "auth.signIn", "auth.fetchAccessTokenWithRefreshToken", "auth.signUpWithEmailAndPassword", "auth.activateEndUserMail", "auth.sendPasswordResetEmail", "auth.resetPasswordWithToken", "auth.isUsernameRegistered"], Ae = { "X-SDK-Version": "1.3.5" };
function Pe(e, t2, n2) {
  const s2 = e[t2];
  e[t2] = function(t3) {
    const o2 = {}, r2 = {};
    n2.forEach((n3) => {
      const { data: s3, headers: i3 } = n3.call(e, t3);
      Object.assign(o2, s3), Object.assign(r2, i3);
    });
    const i2 = t3.data;
    return i2 && (() => {
      var e2;
      if (e2 = i2, "[object FormData]" !== Object.prototype.toString.call(e2))
        t3.data = { ...i2, ...o2 };
      else
        for (const e3 in o2)
          i2.append(e3, o2[e3]);
    })(), t3.headers = { ...t3.headers || {}, ...r2 }, s2.call(e, t3);
  };
}
function Ie() {
  const e = Math.random().toString(16).slice(2);
  return { data: { seqId: e }, headers: { ...Ae, "x-seqid": e } };
}
class be {
  constructor(e = {}) {
    var t2;
    this.config = e, this._reqClass = new se.adapter.reqClass({ timeout: this.config.timeout, timeoutMsg: `请求在${this.config.timeout / 1e3}s内未完成，已中断`, restrictedMethods: ["post"] }), this._cache = le(this.config.env), this._localCache = (t2 = this.config.env, ue[t2]), Pe(this._reqClass, "post", [Ie]), Pe(this._reqClass, "upload", [Ie]), Pe(this._reqClass, "download", [Ie]);
  }
  async post(e) {
    return await this._reqClass.post(e);
  }
  async upload(e) {
    return await this._reqClass.upload(e);
  }
  async download(e) {
    return await this._reqClass.download(e);
  }
  async refreshAccessToken() {
    let e, t2;
    this._refreshAccessTokenPromise || (this._refreshAccessTokenPromise = this._refreshAccessToken());
    try {
      e = await this._refreshAccessTokenPromise;
    } catch (e2) {
      t2 = e2;
    }
    if (this._refreshAccessTokenPromise = null, this._shouldRefreshAccessTokenHook = null, t2)
      throw t2;
    return e;
  }
  async _refreshAccessToken() {
    const { accessTokenKey: e, accessTokenExpireKey: t2, refreshTokenKey: n2, loginTypeKey: s2, anonymousUuidKey: o2 } = this._cache.keys;
    this._cache.removeStore(e), this._cache.removeStore(t2);
    let r2 = this._cache.getStore(n2);
    if (!r2)
      throw new M({ message: "未登录CloudBase" });
    const i2 = { refresh_token: r2 }, a2 = await this.request("auth.fetchAccessTokenWithRefreshToken", i2);
    if (a2.data.code) {
      const { code: e2 } = a2.data;
      if ("SIGN_PARAM_INVALID" === e2 || "REFRESH_TOKEN_EXPIRED" === e2 || "INVALID_REFRESH_TOKEN" === e2) {
        if (this._cache.getStore(s2) === Se.ANONYMOUS && "INVALID_REFRESH_TOKEN" === e2) {
          const e3 = this._cache.getStore(o2), t3 = this._cache.getStore(n2), s3 = await this.send("auth.signInAnonymously", { anonymous_uuid: e3, refresh_token: t3 });
          return this.setRefreshToken(s3.refresh_token), this._refreshAccessToken();
        }
        pe(_e), this._cache.removeStore(n2);
      }
      throw new M({ code: a2.data.code, message: `刷新access token失败：${a2.data.code}` });
    }
    if (a2.data.access_token)
      return pe(Te), this._cache.setStore(e, a2.data.access_token), this._cache.setStore(t2, a2.data.access_token_expire + Date.now()), { accessToken: a2.data.access_token, accessTokenExpire: a2.data.access_token_expire };
    a2.data.refresh_token && (this._cache.removeStore(n2), this._cache.setStore(n2, a2.data.refresh_token), this._refreshAccessToken());
  }
  async getAccessToken() {
    const { accessTokenKey: e, accessTokenExpireKey: t2, refreshTokenKey: n2 } = this._cache.keys;
    if (!this._cache.getStore(n2))
      throw new M({ message: "refresh token不存在，登录状态异常" });
    let s2 = this._cache.getStore(e), o2 = this._cache.getStore(t2), r2 = true;
    return this._shouldRefreshAccessTokenHook && !await this._shouldRefreshAccessTokenHook(s2, o2) && (r2 = false), (!s2 || !o2 || o2 < Date.now()) && r2 ? this.refreshAccessToken() : { accessToken: s2, accessTokenExpire: o2 };
  }
  async request(e, t2, n2) {
    const s2 = `x-tcb-trace_${this.config.env}`;
    let o2 = "application/x-www-form-urlencoded";
    const r2 = { action: e, env: this.config.env, dataVersion: "2019-08-16", ...t2 };
    if (-1 === ve.indexOf(e)) {
      const { refreshTokenKey: e2 } = this._cache.keys;
      this._cache.getStore(e2) && (r2.access_token = (await this.getAccessToken()).accessToken);
    }
    let i2;
    if ("storage.uploadFile" === e) {
      i2 = new FormData();
      for (let e2 in i2)
        i2.hasOwnProperty(e2) && void 0 !== i2[e2] && i2.append(e2, r2[e2]);
      o2 = "multipart/form-data";
    } else {
      o2 = "application/json", i2 = {};
      for (let e2 in r2)
        void 0 !== r2[e2] && (i2[e2] = r2[e2]);
    }
    let a2 = { headers: { "content-type": o2 } };
    n2 && n2.onUploadProgress && (a2.onUploadProgress = n2.onUploadProgress);
    const c2 = this._localCache.getStore(s2);
    c2 && (a2.headers["X-TCB-Trace"] = c2);
    const { parse: u2, inQuery: l2, search: h2 } = t2;
    let d2 = { env: this.config.env };
    u2 && (d2.parse = true), l2 && (d2 = { ...l2, ...d2 });
    let f2 = function(e2, t3, n3 = {}) {
      const s3 = /\?/.test(t3);
      let o3 = "";
      for (let e3 in n3)
        "" === o3 ? !s3 && (t3 += "?") : o3 += "&", o3 += `${e3}=${encodeURIComponent(n3[e3])}`;
      return /^http(s)?\:\/\//.test(t3 += o3) ? t3 : `${e2}${t3}`;
    }(Y, "//tcb-api.tencentcloudapi.com/web", d2);
    h2 && (f2 += h2);
    const g2 = await this.post({ url: f2, data: i2, ...a2 }), p = g2.header && g2.header["x-tcb-trace"];
    if (p && this._localCache.setStore(s2, p), 200 !== Number(g2.status) && 200 !== Number(g2.statusCode) || !g2.data)
      throw new M({ code: "NETWORK_ERROR", message: "network request error" });
    return g2;
  }
  async send(e, t2 = {}) {
    const n2 = await this.request(e, t2, { onUploadProgress: t2.onUploadProgress });
    if ("ACCESS_TOKEN_EXPIRED" === n2.data.code && -1 === ve.indexOf(e)) {
      await this.refreshAccessToken();
      const n3 = await this.request(e, t2, { onUploadProgress: t2.onUploadProgress });
      if (n3.data.code)
        throw new M({ code: n3.data.code, message: n3.data.message });
      return n3.data;
    }
    if (n2.data.code)
      throw new M({ code: n2.data.code, message: n2.data.message });
    return n2.data;
  }
  setRefreshToken(e) {
    const { accessTokenKey: t2, accessTokenExpireKey: n2, refreshTokenKey: s2 } = this._cache.keys;
    this._cache.removeStore(t2), this._cache.removeStore(n2), this._cache.setStore(s2, e);
  }
}
const Oe = {};
function Ce(e) {
  return Oe[e];
}
class Ee {
  constructor(e) {
    this.config = e, this._cache = le(e.env), this._request = Ce(e.env);
  }
  setRefreshToken(e) {
    const { accessTokenKey: t2, accessTokenExpireKey: n2, refreshTokenKey: s2 } = this._cache.keys;
    this._cache.removeStore(t2), this._cache.removeStore(n2), this._cache.setStore(s2, e);
  }
  setAccessToken(e, t2) {
    const { accessTokenKey: n2, accessTokenExpireKey: s2 } = this._cache.keys;
    this._cache.setStore(n2, e), this._cache.setStore(s2, t2);
  }
  async refreshUserInfo() {
    const { data: e } = await this._request.send("auth.getUserInfo", {});
    return this.setLocalUserInfo(e), e;
  }
  setLocalUserInfo(e) {
    const { userInfoKey: t2 } = this._cache.keys;
    this._cache.setStore(t2, e);
  }
}
class Re {
  constructor(e) {
    if (!e)
      throw new M({ code: "PARAM_ERROR", message: "envId is not defined" });
    this._envId = e, this._cache = le(this._envId), this._request = Ce(this._envId), this.setUserInfo();
  }
  linkWithTicket(e) {
    if ("string" != typeof e)
      throw new M({ code: "PARAM_ERROR", message: "ticket must be string" });
    return this._request.send("auth.linkWithTicket", { ticket: e });
  }
  linkWithRedirect(e) {
    e.signInWithRedirect();
  }
  updatePassword(e, t2) {
    return this._request.send("auth.updatePassword", { oldPassword: t2, newPassword: e });
  }
  updateEmail(e) {
    return this._request.send("auth.updateEmail", { newEmail: e });
  }
  updateUsername(e) {
    if ("string" != typeof e)
      throw new M({ code: "PARAM_ERROR", message: "username must be a string" });
    return this._request.send("auth.updateUsername", { username: e });
  }
  async getLinkedUidList() {
    const { data: e } = await this._request.send("auth.getLinkedUidList", {});
    let t2 = false;
    const { users: n2 } = e;
    return n2.forEach((e2) => {
      e2.wxOpenId && e2.wxPublicId && (t2 = true);
    }), { users: n2, hasPrimaryUid: t2 };
  }
  setPrimaryUid(e) {
    return this._request.send("auth.setPrimaryUid", { uid: e });
  }
  unlink(e) {
    return this._request.send("auth.unlink", { platform: e });
  }
  async update(e) {
    const { nickName: t2, gender: n2, avatarUrl: s2, province: o2, country: r2, city: i2 } = e, { data: a2 } = await this._request.send("auth.updateUserInfo", { nickName: t2, gender: n2, avatarUrl: s2, province: o2, country: r2, city: i2 });
    this.setLocalUserInfo(a2);
  }
  async refresh() {
    const { data: e } = await this._request.send("auth.getUserInfo", {});
    return this.setLocalUserInfo(e), e;
  }
  setUserInfo() {
    const { userInfoKey: e } = this._cache.keys, t2 = this._cache.getStore(e);
    ["uid", "loginType", "openid", "wxOpenId", "wxPublicId", "unionId", "qqMiniOpenId", "email", "hasPassword", "customUserId", "nickName", "gender", "avatarUrl"].forEach((e2) => {
      this[e2] = t2[e2];
    }), this.location = { country: t2.country, province: t2.province, city: t2.city };
  }
  setLocalUserInfo(e) {
    const { userInfoKey: t2 } = this._cache.keys;
    this._cache.setStore(t2, e), this.setUserInfo();
  }
}
class Ue {
  constructor(e) {
    if (!e)
      throw new M({ code: "PARAM_ERROR", message: "envId is not defined" });
    this._cache = le(e);
    const { refreshTokenKey: t2, accessTokenKey: n2, accessTokenExpireKey: s2 } = this._cache.keys, o2 = this._cache.getStore(t2), r2 = this._cache.getStore(n2), i2 = this._cache.getStore(s2);
    this.credential = { refreshToken: o2, accessToken: r2, accessTokenExpire: i2 }, this.user = new Re(e);
  }
  get isAnonymousAuth() {
    return this.loginType === Se.ANONYMOUS;
  }
  get isCustomAuth() {
    return this.loginType === Se.CUSTOM;
  }
  get isWeixinAuth() {
    return this.loginType === Se.WECHAT || this.loginType === Se.WECHAT_OPEN || this.loginType === Se.WECHAT_PUBLIC;
  }
  get loginType() {
    return this._cache.getStore(this._cache.keys.loginTypeKey);
  }
}
class xe extends Ee {
  async signIn() {
    this._cache.updatePersistence("local");
    const { anonymousUuidKey: e, refreshTokenKey: t2 } = this._cache.keys, n2 = this._cache.getStore(e) || void 0, s2 = this._cache.getStore(t2) || void 0, o2 = await this._request.send("auth.signInAnonymously", { anonymous_uuid: n2, refresh_token: s2 });
    if (o2.uuid && o2.refresh_token) {
      this._setAnonymousUUID(o2.uuid), this.setRefreshToken(o2.refresh_token), await this._request.refreshAccessToken(), pe(ye), pe(we, { env: this.config.env, loginType: Se.ANONYMOUS, persistence: "local" });
      const e2 = new Ue(this.config.env);
      return await e2.user.refresh(), e2;
    }
    throw new M({ message: "匿名登录失败" });
  }
  async linkAndRetrieveDataWithTicket(e) {
    const { anonymousUuidKey: t2, refreshTokenKey: n2 } = this._cache.keys, s2 = this._cache.getStore(t2), o2 = this._cache.getStore(n2), r2 = await this._request.send("auth.linkAndRetrieveDataWithTicket", { anonymous_uuid: s2, refresh_token: o2, ticket: e });
    if (r2.refresh_token)
      return this._clearAnonymousUUID(), this.setRefreshToken(r2.refresh_token), await this._request.refreshAccessToken(), pe(ke, { env: this.config.env }), pe(we, { loginType: Se.CUSTOM, persistence: "local" }), { credential: { refreshToken: r2.refresh_token } };
    throw new M({ message: "匿名转化失败" });
  }
  _setAnonymousUUID(e) {
    const { anonymousUuidKey: t2, loginTypeKey: n2 } = this._cache.keys;
    this._cache.removeStore(t2), this._cache.setStore(t2, e), this._cache.setStore(n2, Se.ANONYMOUS);
  }
  _clearAnonymousUUID() {
    this._cache.removeStore(this._cache.keys.anonymousUuidKey);
  }
}
class Le extends Ee {
  async signIn(e) {
    if ("string" != typeof e)
      throw new M({ param: "PARAM_ERROR", message: "ticket must be a string" });
    const { refreshTokenKey: t2 } = this._cache.keys, n2 = await this._request.send("auth.signInWithTicket", { ticket: e, refresh_token: this._cache.getStore(t2) || "" });
    if (n2.refresh_token)
      return this.setRefreshToken(n2.refresh_token), await this._request.refreshAccessToken(), pe(ye), pe(we, { env: this.config.env, loginType: Se.CUSTOM, persistence: this.config.persistence }), await this.refreshUserInfo(), new Ue(this.config.env);
    throw new M({ message: "自定义登录失败" });
  }
}
class De extends Ee {
  async signIn(e, t2) {
    if ("string" != typeof e)
      throw new M({ code: "PARAM_ERROR", message: "email must be a string" });
    const { refreshTokenKey: n2 } = this._cache.keys, s2 = await this._request.send("auth.signIn", { loginType: "EMAIL", email: e, password: t2, refresh_token: this._cache.getStore(n2) || "" }), { refresh_token: o2, access_token: r2, access_token_expire: i2 } = s2;
    if (o2)
      return this.setRefreshToken(o2), r2 && i2 ? this.setAccessToken(r2, i2) : await this._request.refreshAccessToken(), await this.refreshUserInfo(), pe(ye), pe(we, { env: this.config.env, loginType: Se.EMAIL, persistence: this.config.persistence }), new Ue(this.config.env);
    throw s2.code ? new M({ code: s2.code, message: `邮箱登录失败: ${s2.message}` }) : new M({ message: "邮箱登录失败" });
  }
  async activate(e) {
    return this._request.send("auth.activateEndUserMail", { token: e });
  }
  async resetPasswordWithToken(e, t2) {
    return this._request.send("auth.resetPasswordWithToken", { token: e, newPassword: t2 });
  }
}
class Ne extends Ee {
  async signIn(e, t2) {
    if ("string" != typeof e)
      throw new M({ code: "PARAM_ERROR", message: "username must be a string" });
    "string" != typeof t2 && (t2 = "", console.warn("password is empty"));
    const { refreshTokenKey: n2 } = this._cache.keys, s2 = await this._request.send("auth.signIn", { loginType: Se.USERNAME, username: e, password: t2, refresh_token: this._cache.getStore(n2) || "" }), { refresh_token: o2, access_token_expire: r2, access_token: i2 } = s2;
    if (o2)
      return this.setRefreshToken(o2), i2 && r2 ? this.setAccessToken(i2, r2) : await this._request.refreshAccessToken(), await this.refreshUserInfo(), pe(ye), pe(we, { env: this.config.env, loginType: Se.USERNAME, persistence: this.config.persistence }), new Ue(this.config.env);
    throw s2.code ? new M({ code: s2.code, message: `用户名密码登录失败: ${s2.message}` }) : new M({ message: "用户名密码登录失败" });
  }
}
class qe {
  constructor(e) {
    this.config = e, this._cache = le(e.env), this._request = Ce(e.env), this._onAnonymousConverted = this._onAnonymousConverted.bind(this), this._onLoginTypeChanged = this._onLoginTypeChanged.bind(this), ge(we, this._onLoginTypeChanged);
  }
  get currentUser() {
    const e = this.hasLoginState();
    return e && e.user || null;
  }
  get loginType() {
    return this._cache.getStore(this._cache.keys.loginTypeKey);
  }
  anonymousAuthProvider() {
    return new xe(this.config);
  }
  customAuthProvider() {
    return new Le(this.config);
  }
  emailAuthProvider() {
    return new De(this.config);
  }
  usernameAuthProvider() {
    return new Ne(this.config);
  }
  async signInAnonymously() {
    return new xe(this.config).signIn();
  }
  async signInWithEmailAndPassword(e, t2) {
    return new De(this.config).signIn(e, t2);
  }
  signInWithUsernameAndPassword(e, t2) {
    return new Ne(this.config).signIn(e, t2);
  }
  async linkAndRetrieveDataWithTicket(e) {
    this._anonymousAuthProvider || (this._anonymousAuthProvider = new xe(this.config)), ge(ke, this._onAnonymousConverted);
    return await this._anonymousAuthProvider.linkAndRetrieveDataWithTicket(e);
  }
  async signOut() {
    if (this.loginType === Se.ANONYMOUS)
      throw new M({ message: "匿名用户不支持登出操作" });
    const { refreshTokenKey: e, accessTokenKey: t2, accessTokenExpireKey: n2 } = this._cache.keys, s2 = this._cache.getStore(e);
    if (!s2)
      return;
    const o2 = await this._request.send("auth.logout", { refresh_token: s2 });
    return this._cache.removeStore(e), this._cache.removeStore(t2), this._cache.removeStore(n2), pe(ye), pe(we, { env: this.config.env, loginType: Se.NULL, persistence: this.config.persistence }), o2;
  }
  async signUpWithEmailAndPassword(e, t2) {
    return this._request.send("auth.signUpWithEmailAndPassword", { email: e, password: t2 });
  }
  async sendPasswordResetEmail(e) {
    return this._request.send("auth.sendPasswordResetEmail", { email: e });
  }
  onLoginStateChanged(e) {
    ge(ye, () => {
      const t3 = this.hasLoginState();
      e.call(this, t3);
    });
    const t2 = this.hasLoginState();
    e.call(this, t2);
  }
  onLoginStateExpired(e) {
    ge(_e, e.bind(this));
  }
  onAccessTokenRefreshed(e) {
    ge(Te, e.bind(this));
  }
  onAnonymousConverted(e) {
    ge(ke, e.bind(this));
  }
  onLoginTypeChanged(e) {
    ge(we, () => {
      const t2 = this.hasLoginState();
      e.call(this, t2);
    });
  }
  async getAccessToken() {
    return { accessToken: (await this._request.getAccessToken()).accessToken, env: this.config.env };
  }
  hasLoginState() {
    const { refreshTokenKey: e } = this._cache.keys;
    return this._cache.getStore(e) ? new Ue(this.config.env) : null;
  }
  async isUsernameRegistered(e) {
    if ("string" != typeof e)
      throw new M({ code: "PARAM_ERROR", message: "username must be a string" });
    const { data: t2 } = await this._request.send("auth.isUsernameRegistered", { username: e });
    return t2 && t2.isRegistered;
  }
  getLoginState() {
    return Promise.resolve(this.hasLoginState());
  }
  async signInWithTicket(e) {
    return new Le(this.config).signIn(e);
  }
  shouldRefreshAccessToken(e) {
    this._request._shouldRefreshAccessTokenHook = e.bind(this);
  }
  getUserInfo() {
    return this._request.send("auth.getUserInfo", {}).then((e) => e.code ? e : { ...e.data, requestId: e.seqId });
  }
  getAuthHeader() {
    const { refreshTokenKey: e, accessTokenKey: t2 } = this._cache.keys, n2 = this._cache.getStore(e);
    return { "x-cloudbase-credentials": this._cache.getStore(t2) + "/@@/" + n2 };
  }
  _onAnonymousConverted(e) {
    const { env: t2 } = e.data;
    t2 === this.config.env && this._cache.updatePersistence(this.config.persistence);
  }
  _onLoginTypeChanged(e) {
    const { loginType: t2, persistence: n2, env: s2 } = e.data;
    s2 === this.config.env && (this._cache.updatePersistence(n2), this._cache.setStore(this._cache.keys.loginTypeKey, t2));
  }
}
const Fe = function(e, t2) {
  t2 = t2 || Q();
  const n2 = Ce(this.config.env), { cloudPath: s2, filePath: o2, onUploadProgress: r2, fileType: i2 = "image" } = e;
  return n2.send("storage.getUploadMetadata", { path: s2 }).then((e2) => {
    const { data: { url: a2, authorization: c2, token: u2, fileId: l2, cosFileId: h2 }, requestId: d2 } = e2, f2 = { key: s2, signature: c2, "x-cos-meta-fileid": h2, success_action_status: "201", "x-cos-security-token": u2 };
    n2.upload({ url: a2, data: f2, file: o2, name: s2, fileType: i2, onUploadProgress: r2 }).then((e3) => {
      201 === e3.statusCode ? t2(null, { fileID: l2, requestId: d2 }) : t2(new M({ code: "STORAGE_REQUEST_FAIL", message: `STORAGE_REQUEST_FAIL: ${e3.data}` }));
    }).catch((e3) => {
      t2(e3);
    });
  }).catch((e2) => {
    t2(e2);
  }), t2.promise;
}, Me = function(e, t2) {
  t2 = t2 || Q();
  const n2 = Ce(this.config.env), { cloudPath: s2 } = e;
  return n2.send("storage.getUploadMetadata", { path: s2 }).then((e2) => {
    t2(null, e2);
  }).catch((e2) => {
    t2(e2);
  }), t2.promise;
}, $e = function({ fileList: e }, t2) {
  if (t2 = t2 || Q(), !e || !Array.isArray(e))
    return { code: "INVALID_PARAM", message: "fileList必须是非空的数组" };
  for (let t3 of e)
    if (!t3 || "string" != typeof t3)
      return { code: "INVALID_PARAM", message: "fileList的元素必须是非空的字符串" };
  const n2 = { fileid_list: e };
  return Ce(this.config.env).send("storage.batchDeleteFile", n2).then((e2) => {
    e2.code ? t2(null, e2) : t2(null, { fileList: e2.data.delete_list, requestId: e2.requestId });
  }).catch((e2) => {
    t2(e2);
  }), t2.promise;
}, je = function({ fileList: e }, t2) {
  t2 = t2 || Q(), e && Array.isArray(e) || t2(null, { code: "INVALID_PARAM", message: "fileList必须是非空的数组" });
  let n2 = [];
  for (let s3 of e)
    "object" == typeof s3 ? (s3.hasOwnProperty("fileID") && s3.hasOwnProperty("maxAge") || t2(null, { code: "INVALID_PARAM", message: "fileList的元素必须是包含fileID和maxAge的对象" }), n2.push({ fileid: s3.fileID, max_age: s3.maxAge })) : "string" == typeof s3 ? n2.push({ fileid: s3 }) : t2(null, { code: "INVALID_PARAM", message: "fileList的元素必须是字符串" });
  const s2 = { file_list: n2 };
  return Ce(this.config.env).send("storage.batchGetDownloadUrl", s2).then((e2) => {
    e2.code ? t2(null, e2) : t2(null, { fileList: e2.data.download_list, requestId: e2.requestId });
  }).catch((e2) => {
    t2(e2);
  }), t2.promise;
}, Ke = async function({ fileID: e }, t2) {
  const n2 = (await je.call(this, { fileList: [{ fileID: e, maxAge: 600 }] })).fileList[0];
  if ("SUCCESS" !== n2.code)
    return t2 ? t2(n2) : new Promise((e2) => {
      e2(n2);
    });
  const s2 = Ce(this.config.env);
  let o2 = n2.download_url;
  if (o2 = encodeURI(o2), !t2)
    return s2.download({ url: o2 });
  t2(await s2.download({ url: o2 }));
}, Be = function({ name: e, data: t2, query: n2, parse: s2, search: o2 }, r2) {
  const i2 = r2 || Q();
  let a2;
  try {
    a2 = t2 ? JSON.stringify(t2) : "";
  } catch (e2) {
    return Promise.reject(e2);
  }
  if (!e)
    return Promise.reject(new M({ code: "PARAM_ERROR", message: "函数名不能为空" }));
  const c2 = { inQuery: n2, parse: s2, search: o2, function_name: e, request_data: a2 };
  return Ce(this.config.env).send("functions.invokeFunction", c2).then((e2) => {
    if (e2.code)
      i2(null, e2);
    else {
      let t3 = e2.data.response_data;
      if (s2)
        i2(null, { result: t3, requestId: e2.requestId });
      else
        try {
          t3 = JSON.parse(e2.data.response_data), i2(null, { result: t3, requestId: e2.requestId });
        } catch (e3) {
          i2(new M({ message: "response data must be json" }));
        }
    }
    return i2.promise;
  }).catch((e2) => {
    i2(e2);
  }), i2.promise;
}, He = { timeout: 15e3, persistence: "session" }, We = {};
class ze {
  constructor(e) {
    this.config = e || this.config, this.authObj = void 0;
  }
  init(e) {
    switch (se.adapter || (this.requestClient = new se.adapter.reqClass({ timeout: e.timeout || 5e3, timeoutMsg: `请求在${(e.timeout || 5e3) / 1e3}s内未完成，已中断` })), this.config = { ...He, ...e }, true) {
      case this.config.timeout > 6e5:
        console.warn("timeout大于可配置上限[10分钟]，已重置为上限数值"), this.config.timeout = 6e5;
        break;
      case this.config.timeout < 100:
        console.warn("timeout小于可配置下限[100ms]，已重置为下限数值"), this.config.timeout = 100;
    }
    return new ze(this.config);
  }
  auth({ persistence: e } = {}) {
    if (this.authObj)
      return this.authObj;
    const t2 = e || se.adapter.primaryStorage || He.persistence;
    var n2;
    return t2 !== this.config.persistence && (this.config.persistence = t2), function(e2) {
      const { env: t3 } = e2;
      ce[t3] = new ae(e2), ue[t3] = new ae({ ...e2, persistence: "local" });
    }(this.config), n2 = this.config, Oe[n2.env] = new be(n2), this.authObj = new qe(this.config), this.authObj;
  }
  on(e, t2) {
    return ge.apply(this, [e, t2]);
  }
  off(e, t2) {
    return me.apply(this, [e, t2]);
  }
  callFunction(e, t2) {
    return Be.apply(this, [e, t2]);
  }
  deleteFile(e, t2) {
    return $e.apply(this, [e, t2]);
  }
  getTempFileURL(e, t2) {
    return je.apply(this, [e, t2]);
  }
  downloadFile(e, t2) {
    return Ke.apply(this, [e, t2]);
  }
  uploadFile(e, t2) {
    return Fe.apply(this, [e, t2]);
  }
  getUploadMetadata(e, t2) {
    return Me.apply(this, [e, t2]);
  }
  registerExtension(e) {
    We[e.name] = e;
  }
  async invokeExtension(e, t2) {
    const n2 = We[e];
    if (!n2)
      throw new M({ message: `扩展${e} 必须先注册` });
    return await n2.invoke(t2, this);
  }
  useAdapters(e) {
    const { adapter: t2, runtime: n2 } = ne(e) || {};
    t2 && (se.adapter = t2), n2 && (se.runtime = n2);
  }
}
var Ve = new ze();
function Je(e, t2, n2) {
  void 0 === n2 && (n2 = {});
  var s2 = /\?/.test(t2), o2 = "";
  for (var r2 in n2)
    "" === o2 ? !s2 && (t2 += "?") : o2 += "&", o2 += r2 + "=" + encodeURIComponent(n2[r2]);
  return /^http(s)?:\/\//.test(t2 += o2) ? t2 : "" + e + t2;
}
class Ye {
  post(e) {
    const { url: t2, data: n2, headers: s2 } = e;
    return new Promise((e2, o2) => {
      H.request({ url: Je("https:", t2), data: n2, method: "POST", header: s2, success(t3) {
        e2(t3);
      }, fail(e3) {
        o2(e3);
      } });
    });
  }
  upload(e) {
    return new Promise((t2, n2) => {
      const { url: s2, file: o2, data: r2, headers: i2, fileType: a2 } = e, c2 = H.uploadFile({ url: Je("https:", s2), name: "file", formData: Object.assign({}, r2), filePath: o2, fileType: a2, header: i2, success(e2) {
        const n3 = { statusCode: e2.statusCode, data: e2.data || {} };
        200 === e2.statusCode && r2.success_action_status && (n3.statusCode = parseInt(r2.success_action_status, 10)), t2(n3);
      }, fail(e2) {
        n2(new Error(e2.errMsg || "uploadFile:fail"));
      } });
      "function" == typeof e.onUploadProgress && c2 && "function" == typeof c2.onProgressUpdate && c2.onProgressUpdate((t3) => {
        e.onUploadProgress({ loaded: t3.totalBytesSent, total: t3.totalBytesExpectedToSend });
      });
    });
  }
}
const Xe = { setItem(e, t2) {
  H.setStorageSync(e, t2);
}, getItem: (e) => H.getStorageSync(e), removeItem(e) {
  H.removeStorageSync(e);
}, clear() {
  H.clearStorageSync();
} };
var Ge = { genAdapter: function() {
  return { root: {}, reqClass: Ye, localStorage: Xe, primaryStorage: "local" };
}, isMatch: function() {
  return true;
}, runtime: "uni_app" };
Ve.useAdapters(Ge);
const Qe = Ve, Ze = Qe.init;
Qe.init = function(e) {
  e.env = e.spaceId;
  const t2 = Ze.call(this, e);
  t2.config.provider = "tencent", t2.config.spaceId = e.spaceId;
  const n2 = t2.auth;
  return t2.auth = function(e2) {
    const t3 = n2.call(this, e2);
    return ["linkAndRetrieveDataWithTicket", "signInAnonymously", "signOut", "getAccessToken", "getLoginState", "signInWithTicket", "getUserInfo"].forEach((e3) => {
      t3[e3] = F(t3[e3]).bind(t3);
    }), t3;
  }, t2.customAuth = t2.auth, t2;
};
var et = Qe;
function tt(e) {
  return e && tt(e.__v_raw) || e;
}
function nt() {
  return { token: H.getStorageSync("uni_id_token") || H.getStorageSync("uniIdToken"), tokenExpired: H.getStorageSync("uni_id_token_expired") };
}
function st({ token: e, tokenExpired: t2 } = {}) {
  e && H.setStorageSync("uni_id_token", e), t2 && H.setStorageSync("uni_id_token_expired", t2);
}
var rt = class extends V {
  getAccessToken() {
    return new Promise((e, t2) => {
      const n2 = "Anonymous_Access_token";
      this.setAccessToken(n2), e(n2);
    });
  }
  setupRequest(e, t2) {
    const n2 = Object.assign({}, e, { spaceId: this.config.spaceId, timestamp: Date.now() }), s2 = { "Content-Type": "application/json" };
    "auth" !== t2 && (n2.token = this.accessToken, s2["x-basement-token"] = this.accessToken), s2["x-serverless-sign"] = B.sign(n2, this.config.clientSecret);
    const o2 = K();
    s2["x-client-info"] = encodeURIComponent(JSON.stringify(o2));
    const { token: r2 } = nt();
    return s2["x-client-token"] = r2, { url: this.config.requestUrl, method: "POST", data: n2, dataType: "json", header: JSON.parse(JSON.stringify(s2)) };
  }
  uploadFileToOSS({ url: e, formData: t2, name: n2, filePath: s2, fileType: o2, onUploadProgress: r2 }) {
    return new Promise((i2, a2) => {
      const c2 = this.adapter.uploadFile({ url: e, formData: t2, name: n2, filePath: s2, fileType: o2, success(e2) {
        e2 && e2.statusCode < 400 ? i2(e2) : a2(new M({ code: "UPLOAD_FAILED", message: "文件上传失败" }));
      }, fail(e2) {
        a2(new M({ code: e2.code || "UPLOAD_FAILED", message: e2.message || e2.errMsg || "文件上传失败" }));
      } });
      "function" == typeof r2 && c2 && "function" == typeof c2.onProgressUpdate && c2.onProgressUpdate((e2) => {
        r2({ loaded: e2.totalBytesSent, total: e2.totalBytesExpectedToSend });
      });
    });
  }
  uploadFile({ filePath: e, cloudPath: t2, fileType: n2 = "image", onUploadProgress: s2 }) {
    if (!t2)
      throw new M({ code: "CLOUDPATH_REQUIRED", message: "cloudPath不可为空" });
    let o2;
    return this.getOSSUploadOptionsFromPath({ cloudPath: t2 }).then((t3) => {
      const { url: r2, formData: i2, name: a2 } = t3.result;
      o2 = t3.result.fileUrl;
      const c2 = { url: r2, formData: i2, name: a2, filePath: e, fileType: n2 };
      return this.uploadFileToOSS(Object.assign({}, c2, { onUploadProgress: s2 }));
    }).then(() => this.reportOSSUpload({ cloudPath: t2 })).then((t3) => new Promise((n3, s3) => {
      t3.success ? n3({ success: true, filePath: e, fileID: o2 }) : s3(new M({ code: "UPLOAD_FAILED", message: "文件上传失败" }));
    }));
  }
  deleteFile({ fileList: e }) {
    const t2 = { method: "serverless.file.resource.delete", params: JSON.stringify({ fileList: e }) };
    return this.request(this.setupRequest(t2));
  }
  getTempFileURL({ fileList: e } = {}) {
    const t2 = { method: "serverless.file.resource.getTempFileURL", params: JSON.stringify({ fileList: e }) };
    return this.request(this.setupRequest(t2));
  }
};
var it = { init(e) {
  const t2 = new rt(e), n2 = { signInAnonymously: function() {
    return t2.authorize();
  }, getLoginState: function() {
    return Promise.resolve(false);
  } };
  return t2.auth = function() {
    return n2;
  }, t2.customAuth = t2.auth, t2;
} };
function at({ data: e }) {
  let t2;
  t2 = K();
  const n2 = JSON.parse(JSON.stringify(e || {}));
  if (Object.assign(n2, { clientInfo: t2 }), !n2.uniIdToken) {
    const { token: e2 } = nt();
    e2 && (n2.uniIdToken = e2);
  }
  return n2;
}
const ut = [{ rule: /fc_function_not_found|FUNCTION_NOT_FOUND/, content: "，云函数[{functionName}]在云端不存在，请检查此云函数名称是否正确以及该云函数是否已上传到服务空间", mode: "append" }];
var lt = /[\\^$.*+?()[\]{}|]/g, ht = RegExp(lt.source);
function dt(e, t2, n2) {
  return e.replace(new RegExp((s2 = t2) && ht.test(s2) ? s2.replace(lt, "\\$&") : s2, "g"), n2);
  var s2;
}
function ft({ functionName: e, result: t2, logPvd: n2 }) {
  if (this.config.debugLog && t2 && t2.requestId) {
    const s2 = JSON.stringify({ spaceId: this.config.spaceId, functionName: e, requestId: t2.requestId });
    console.log(`[${n2}-request]${s2}[/${n2}-request]`);
  }
}
function gt(e) {
  const t2 = e.callFunction, n2 = function(n3) {
    const s2 = n3.name;
    n3.data = at.call(e, { data: n3.data });
    const o2 = { aliyun: "aliyun", tencent: "tcb", tcb: "tcb" }[this.config.provider];
    return t2.call(this, n3).then((e2) => (e2.errCode = 0, ft.call(this, { functionName: s2, result: e2, logPvd: o2 }), Promise.resolve(e2)), (e2) => (ft.call(this, { functionName: s2, result: e2, logPvd: o2 }), e2 && e2.message && (e2.message = function({ message: e3 = "", extraInfo: t3 = {}, formatter: n4 = [] } = {}) {
      for (let s3 = 0; s3 < n4.length; s3++) {
        const { rule: o3, content: r2, mode: i2 } = n4[s3], a2 = e3.match(o3);
        if (!a2)
          continue;
        let c2 = r2;
        for (let e4 = 1; e4 < a2.length; e4++)
          c2 = dt(c2, `{$${e4}}`, a2[e4]);
        for (const e4 in t3)
          c2 = dt(c2, `{${e4}}`, t3[e4]);
        return "replace" === i2 ? c2 : e3 + c2;
      }
      return e3;
    }({ message: `[${n3.name}]: ${e2.message}`, formatter: ut, extraInfo: { functionName: s2 } })), Promise.reject(e2)));
  };
  e.callFunction = function(t3) {
    let s2;
    return s2 = n2.call(this, t3), Object.defineProperty(s2, "result", { get: () => (console.warn("当前返回结果为Promise类型，不可直接访问其result属性，详情请参考：https://uniapp.dcloud.net.cn/uniCloud/faq?id=promise"), {}) }), s2;
  };
}
const pt = Symbol("CLIENT_DB_INTERNAL");
function mt(e, t2) {
  return e.then = "DoNotReturnProxyWithAFunctionNamedThen", e._internalType = pt, e.__v_raw = void 0, new Proxy(e, { get(e2, n2, s2) {
    if ("_uniClient" === n2)
      return null;
    if (n2 in e2 || "string" != typeof n2) {
      const t3 = e2[n2];
      return "function" == typeof t3 ? t3.bind(e2) : t3;
    }
    return t2.get(e2, n2, s2);
  } });
}
function yt(e) {
  return { on: (t2, n2) => {
    e[t2] = e[t2] || [], e[t2].indexOf(n2) > -1 || e[t2].push(n2);
  }, off: (t2, n2) => {
    e[t2] = e[t2] || [];
    const s2 = e[t2].indexOf(n2);
    -1 !== s2 && e[t2].splice(s2, 1);
  } };
}
const _t = ["db.Geo", "db.command", "command.aggregate"];
function wt(e, t2) {
  return _t.indexOf(`${e}.${t2}`) > -1;
}
function kt(e) {
  switch (u(e = tt(e))) {
    case "array":
      return e.map((e2) => kt(e2));
    case "object":
      return e._internalType === pt || Object.keys(e).forEach((t2) => {
        e[t2] = kt(e[t2]);
      }), e;
    case "regexp":
      return { $regexp: { source: e.source, flags: e.flags } };
    case "date":
      return { $date: e.toISOString() };
    default:
      return e;
  }
}
function Tt(e) {
  return e && e.content && e.content.$method;
}
class St {
  constructor(e, t2, n2) {
    this.content = e, this.prevStage = t2 || null, this.udb = null, this._database = n2;
  }
  toJSON() {
    let e = this;
    const t2 = [e.content];
    for (; e.prevStage; )
      e = e.prevStage, t2.push(e.content);
    return { $db: t2.reverse().map((e2) => ({ $method: e2.$method, $param: kt(e2.$param) })) };
  }
  getAction() {
    const e = this.toJSON().$db.find((e2) => "action" === e2.$method);
    return e && e.$param && e.$param[0];
  }
  getCommand() {
    return { $db: this.toJSON().$db.filter((e) => "action" !== e.$method) };
  }
  get isAggregate() {
    let e = this;
    for (; e; ) {
      const t2 = Tt(e), n2 = Tt(e.prevStage);
      if ("aggregate" === t2 && "collection" === n2 || "pipeline" === t2)
        return true;
      e = e.prevStage;
    }
    return false;
  }
  get isCommand() {
    let e = this;
    for (; e; ) {
      if ("command" === Tt(e))
        return true;
      e = e.prevStage;
    }
    return false;
  }
  get isAggregateCommand() {
    let e = this;
    for (; e; ) {
      const t2 = Tt(e), n2 = Tt(e.prevStage);
      if ("aggregate" === t2 && "command" === n2)
        return true;
      e = e.prevStage;
    }
    return false;
  }
  get count() {
    if (!this.isAggregate)
      return function() {
        return this._send("count", Array.from(arguments));
      };
    const e = this;
    return function() {
      return vt({ $method: "count", $param: kt(Array.from(arguments)) }, e, this._database);
    };
  }
  get remove() {
    if (!this.isCommand)
      return function() {
        return this._send("remove", Array.from(arguments));
      };
    const e = this;
    return function() {
      return vt({ $method: "remove", $param: kt(Array.from(arguments)) }, e, this._database);
    };
  }
  get() {
    return this._send("get", Array.from(arguments));
  }
  add() {
    return this._send("add", Array.from(arguments));
  }
  update() {
    return this._send("update", Array.from(arguments));
  }
  end() {
    return this._send("end", Array.from(arguments));
  }
  get set() {
    if (!this.isCommand)
      return function() {
        throw new Error("JQL禁止使用set方法");
      };
    const e = this;
    return function() {
      return vt({ $method: "set", $param: kt(Array.from(arguments)) }, e, this._database);
    };
  }
  _send(e, t2) {
    const n2 = this.getAction(), s2 = this.getCommand();
    if (s2.$db.push({ $method: e, $param: kt(t2) }), d)
      ;
    return this._database._callCloudFunction({ action: n2, command: s2 });
  }
}
function vt(e, t2, n2) {
  return mt(new St(e, t2, n2), { get(e2, t3) {
    let s2 = "db";
    return e2 && e2.content && (s2 = e2.content.$method), wt(s2, t3) ? vt({ $method: t3 }, e2, n2) : function() {
      return vt({ $method: t3, $param: kt(Array.from(arguments)) }, e2, n2);
    };
  } });
}
function At({ path: e, method: t2 }) {
  return class {
    constructor() {
      this.param = Array.from(arguments);
    }
    toJSON() {
      return { $newDb: [...e.map((e2) => ({ $method: e2 })), { $method: t2, $param: this.param }] };
    }
  };
}
class Pt extends class {
  constructor({ uniClient: e = {} } = {}) {
    this._uniClient = e, this._authCallBacks = {}, this._dbCallBacks = {}, e.isDefault && (this._dbCallBacks = k("_globalUniCloudDatabaseCallback")), this.auth = yt(this._authCallBacks), Object.assign(this, yt(this._dbCallBacks)), this.env = mt({}, { get: (e2, t2) => ({ $env: t2 }) }), this.Geo = mt({}, { get: (e2, t2) => At({ path: ["Geo"], method: t2 }) }), this.serverDate = At({ path: [], method: "serverDate" }), this.RegExp = At({ path: [], method: "RegExp" });
  }
  getCloudEnv(e) {
    if ("string" != typeof e || !e.trim())
      throw new Error("getCloudEnv参数错误");
    return { $env: e.replace("$cloudEnv_", "") };
  }
  _callback(e, t2) {
    const n2 = this._dbCallBacks;
    n2[e] && n2[e].forEach((e2) => {
      e2(...t2);
    });
  }
  _callbackAuth(e, t2) {
    const n2 = this._authCallBacks;
    n2[e] && n2[e].forEach((e2) => {
      e2(...t2);
    });
  }
  multiSend() {
    const e = Array.from(arguments), t2 = e.map((e2) => {
      const t3 = e2.getAction(), n2 = e2.getCommand();
      if ("getTemp" !== n2.$db[n2.$db.length - 1].$method)
        throw new Error("multiSend只支持子命令内使用getTemp");
      return { action: t3, command: n2 };
    });
    return this._callCloudFunction({ multiCommand: t2, queryList: e });
  }
} {
  _callCloudFunction({ action: e, command: t2, multiCommand: n2, queryList: s2 }) {
    function o2(e2, t3) {
      if (n2 && s2)
        for (let n3 = 0; n3 < s2.length; n3++) {
          const o3 = s2[n3];
          o3.udb && "function" == typeof o3.udb.setResult && (t3 ? o3.udb.setResult(t3) : o3.udb.setResult(e2.result.dataList[n3]));
        }
    }
    const r2 = this;
    function i2(e2) {
      return r2._callback("error", [e2]), P(I("database", "fail"), e2).then(() => P(I("database", "complete"), e2)).then(() => (o2(null, e2), q(O, { type: R, content: e2 }), Promise.reject(e2)));
    }
    const a2 = P(I("database", "invoke")), u2 = this._uniClient;
    return a2.then(() => u2.callFunction({ name: "DCloud-clientDB", type: c, data: { action: e, command: t2, multiCommand: n2 } })).then((e2) => {
      const { code: t3, message: n3, token: s3, tokenExpired: r3, systemInfo: a3 = [] } = e2.result;
      if (a3)
        for (let e3 = 0; e3 < a3.length; e3++) {
          const { level: t4, message: n4, detail: s4 } = a3[e3], o3 = console["app" === g && "warn" === t4 ? "error" : t4] || console.log;
          let r4 = "[System Info]" + n4;
          s4 && (r4 = `${r4}
详细信息：${s4}`), o3(r4);
        }
      if (t3) {
        return i2(new M({ code: t3, message: n3, requestId: e2.requestId }));
      }
      e2.result.errCode = e2.result.code, e2.result.errMsg = e2.result.message, s3 && r3 && (st({ token: s3, tokenExpired: r3 }), this._callbackAuth("refreshToken", [{ token: s3, tokenExpired: r3 }]), this._callback("refreshToken", [{ token: s3, tokenExpired: r3 }]), q(E, { token: s3, tokenExpired: r3 }));
      const c2 = [{ prop: "affectedDocs", tips: "affectedDocs不再推荐使用，请使用inserted/deleted/updated/data.length替代" }, { prop: "code", tips: "code不再推荐使用，请使用errCode替代" }, { prop: "message", tips: "message不再推荐使用，请使用errMsg替代" }];
      for (let t4 = 0; t4 < c2.length; t4++) {
        const { prop: n4, tips: s4 } = c2[t4];
        if (n4 in e2.result) {
          const t5 = e2.result[n4];
          Object.defineProperty(e2.result, n4, { get: () => (console.warn(s4), t5) });
        }
      }
      return function(e3) {
        return P(I("database", "success"), e3).then(() => P(I("database", "complete"), e3)).then(() => (o2(e3, null), q(O, { type: R, content: e3 }), Promise.resolve(e3)));
      }(e2);
    }, (e2) => {
      /fc_function_not_found|FUNCTION_NOT_FOUND/g.test(e2.message) && console.warn("clientDB未初始化，请在web控制台保存一次schema以开启clientDB");
      return i2(new M({ code: e2.code || "SYSTEM_ERROR", message: e2.message, requestId: e2.requestId }));
    });
  }
}
function It(e) {
  e.database = function(t2) {
    if (t2 && Object.keys(t2).length > 0)
      return e.init(t2).database();
    if (this._database)
      return this._database;
    const n2 = function(e2, t3 = {}) {
      return mt(new e2(t3), { get: (e3, t4) => wt("db", t4) ? vt({ $method: t4 }, null, e3) : function() {
        return vt({ $method: t4, $param: kt(Array.from(arguments)) }, null, e3);
      } });
    }(Pt, { uniClient: e });
    return this._database = n2, n2;
  };
}
const bt = "token无效，跳转登录页面", Ot = "token过期，跳转登录页面", Ct = { TOKEN_INVALID_TOKEN_EXPIRED: Ot, TOKEN_INVALID_INVALID_CLIENTID: bt, TOKEN_INVALID: bt, TOKEN_INVALID_WRONG_TOKEN: bt, TOKEN_INVALID_ANONYMOUS_USER: bt }, Et = { "uni-id-token-expired": Ot, "uni-id-check-token-failed": bt, "uni-id-token-not-exist": bt, "uni-id-check-device-feature-failed": bt };
function Rt(e, t2) {
  let n2 = "";
  return n2 = e ? `${e}/${t2}` : t2, n2.replace(/^\//, "");
}
function Ut(e = [], t2 = "") {
  const n2 = [], s2 = [];
  return e.forEach((e2) => {
    true === e2.needLogin ? n2.push(Rt(t2, e2.path)) : false === e2.needLogin && s2.push(Rt(t2, e2.path));
  }), { needLoginPage: n2, notNeedLoginPage: s2 };
}
function xt(e = "", t2 = {}) {
  if (!e)
    return false;
  if (!(t2 && t2.list && t2.list.length))
    return false;
  const n2 = t2.list, s2 = e.split("?")[0].replace(/^\//, "");
  return n2.some((e2) => e2.pagePath === s2);
}
const Lt = !!t.uniIdRouter;
const { loginPage: Dt, routerNeedLogin: Nt, resToLogin: qt, needLoginPage: Ft, notNeedLoginPage: Mt, loginPageInTabBar: $t } = function({ pages: e = [], subPackages: n2 = [], uniIdRouter: s2 = {}, tabBar: o2 = {} } = t) {
  const { loginPage: r2, needLogin: i2 = [], resToLogin: a2 = true } = s2, { needLoginPage: c2, notNeedLoginPage: u2 } = Ut(e), { needLoginPage: l2, notNeedLoginPage: h2 } = function(e2 = []) {
    const t2 = [], n3 = [];
    return e2.forEach((e3) => {
      const { root: s3, pages: o3 = [] } = e3, { needLoginPage: r3, notNeedLoginPage: i3 } = Ut(o3, s3);
      t2.push(...r3), n3.push(...i3);
    }), { needLoginPage: t2, notNeedLoginPage: n3 };
  }(n2);
  return { loginPage: r2, routerNeedLogin: i2, resToLogin: a2, needLoginPage: [...c2, ...l2], notNeedLoginPage: [...u2, ...h2], loginPageInTabBar: xt(r2, o2) };
}();
function jt(e) {
  const t2 = function(e2) {
    const t3 = getCurrentPages$1(), n2 = t3[t3.length - 1].route, s2 = e2.charAt(0), o2 = e2.split("?")[0];
    if ("/" === s2)
      return o2;
    const r2 = o2.replace(/^\//, "").split("/"), i2 = n2.split("/");
    i2.pop();
    for (let e3 = 0; e3 < r2.length; e3++) {
      const t4 = r2[e3];
      ".." === t4 ? i2.pop() : "." !== t4 && i2.push(t4);
    }
    return "" === i2[0] && i2.shift(), i2.join("/");
  }(e).replace(/^\//, "");
  return !(Mt.indexOf(t2) > -1) && (Ft.indexOf(t2) > -1 || Nt.some((t3) => function(e2, t4) {
    return new RegExp(t4).test(e2);
  }(e, t3)));
}
function Kt(e, t2) {
  return "/" !== e.charAt(0) && (e = "/" + e), t2 ? e.indexOf("?") > -1 ? e + `&uniIdRedirectUrl=${encodeURIComponent(t2)}` : e + `?uniIdRedirectUrl=${encodeURIComponent(t2)}` : e;
}
function Bt() {
  const e = ["navigateTo", "redirectTo", "reLaunch", "switchTab"];
  for (let t2 = 0; t2 < e.length; t2++) {
    const n2 = e[t2];
    addInterceptor(n2, { invoke(e2) {
      const { token: t3, tokenExpired: s2 } = nt();
      let o2;
      if (t3) {
        if (s2 < Date.now()) {
          const e3 = "uni-id-token-expired";
          o2 = { errCode: e3, errMsg: Et[e3] };
        }
      } else {
        const e3 = "uni-id-check-token-failed";
        o2 = { errCode: e3, errMsg: Et[e3] };
      }
      if (jt(e2.url) && o2) {
        o2.uniIdRedirectUrl = e2.url;
        if (L(C).length > 0)
          return setTimeout(() => {
            q(C, o2);
          }, 0), e2.url = "", false;
        if (!Dt)
          return e2;
        const t4 = Kt(Dt, o2.uniIdRedirectUrl);
        if ($t) {
          if ("navigateTo" === n2 || "redirectTo" === n2)
            return setTimeout(() => {
              switchTab({ url: t4 });
            }), false;
        } else if ("switchTab" === n2)
          return setTimeout(() => {
            navigateTo({ url: t4 });
          }), false;
        e2.url = t4;
      }
      return e2;
    } });
  }
}
function Ht() {
  this.onResponse((e) => {
    const { type: t2, content: n2 } = e;
    let s2 = false;
    switch (t2) {
      case "cloudobject":
        s2 = function(e2) {
          const { errCode: t3 } = e2;
          return t3 in Et;
        }(n2);
        break;
      case "clientdb":
        s2 = function(e2) {
          const { errCode: t3 } = e2;
          return t3 in Ct;
        }(n2);
    }
    s2 && function(e2 = {}) {
      const t3 = L(C), n3 = getCurrentPages$1(), s3 = n3[n3.length - 1], o2 = s3 && s3.$page && s3.$page.fullPath;
      if (t3.length > 0)
        return q(C, Object.assign({ uniIdRedirectUrl: o2 }, e2));
      Dt && navigateTo({ url: Kt(Dt, o2) });
    }(n2);
  });
}
function Wt(e) {
  e.onNeedLogin = function(e2) {
    D(C, e2);
  }, e.offNeedLogin = function(e2) {
    N(C, e2);
  }, Lt && (k("uni-cloud-status").needLoginInit || (k("uni-cloud-status").needLoginInit = true, function t2() {
    const n2 = getCurrentPages$1();
    n2 && n2[0] ? Bt.call(e) : setTimeout(() => {
      t2();
    }, 30);
  }(), qt && Ht.call(e)));
}
function zt(e) {
  !function(e2) {
    e2.onResponse = function(e3) {
      D(O, e3);
    }, e2.offResponse = function(e3) {
      N(O, e3);
    };
  }(e), Wt(e), function(e2) {
    e2.onRefreshToken = function(e3) {
      D(E, e3);
    }, e2.offRefreshToken = function(e3) {
      N(E, e3);
    };
  }(e);
}
let Vt;
const Jt = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/=", Yt = /^(?:[A-Za-z\d+/]{4})*?(?:[A-Za-z\d+/]{2}(?:==)?|[A-Za-z\d+/]{3}=?)?$/;
function Xt() {
  const e = nt().token || "", t2 = e.split(".");
  if (!e || 3 !== t2.length)
    return { uid: null, role: [], permission: [], tokenExpired: 0 };
  let n2;
  try {
    n2 = JSON.parse((s2 = t2[1], decodeURIComponent(Vt(s2).split("").map(function(e2) {
      return "%" + ("00" + e2.charCodeAt(0).toString(16)).slice(-2);
    }).join(""))));
  } catch (e2) {
    throw new Error("获取当前用户信息出错，详细错误信息为：" + e2.message);
  }
  var s2;
  return n2.tokenExpired = 1e3 * n2.exp, delete n2.exp, delete n2.iat, n2;
}
Vt = "function" != typeof atob ? function(e) {
  if (e = String(e).replace(/[\t\n\f\r ]+/g, ""), !Yt.test(e))
    throw new Error("Failed to execute 'atob' on 'Window': The string to be decoded is not correctly encoded.");
  var t2;
  e += "==".slice(2 - (3 & e.length));
  for (var n2, s2, o2 = "", r2 = 0; r2 < e.length; )
    t2 = Jt.indexOf(e.charAt(r2++)) << 18 | Jt.indexOf(e.charAt(r2++)) << 12 | (n2 = Jt.indexOf(e.charAt(r2++))) << 6 | (s2 = Jt.indexOf(e.charAt(r2++))), o2 += 64 === n2 ? String.fromCharCode(t2 >> 16 & 255) : 64 === s2 ? String.fromCharCode(t2 >> 16 & 255, t2 >> 8 & 255) : String.fromCharCode(t2 >> 16 & 255, t2 >> 8 & 255, 255 & t2);
  return o2;
} : atob;
var Gt = s(function(e, t2) {
  Object.defineProperty(t2, "__esModule", { value: true });
  const n2 = "chooseAndUploadFile:ok", s2 = "chooseAndUploadFile:fail";
  function o2(e2, t3) {
    return e2.tempFiles.forEach((e3, n3) => {
      e3.name || (e3.name = e3.path.substring(e3.path.lastIndexOf("/") + 1)), t3 && (e3.fileType = t3), e3.cloudPath = Date.now() + "_" + n3 + e3.name.substring(e3.name.lastIndexOf("."));
    }), e2.tempFilePaths || (e2.tempFilePaths = e2.tempFiles.map((e3) => e3.path)), e2;
  }
  function r2(e2, t3, { onChooseFile: s3, onUploadProgress: o3 }) {
    return t3.then((e3) => {
      if (s3) {
        const t4 = s3(e3);
        if (void 0 !== t4)
          return Promise.resolve(t4).then((t5) => void 0 === t5 ? e3 : t5);
      }
      return e3;
    }).then((t4) => false === t4 ? { errMsg: n2, tempFilePaths: [], tempFiles: [] } : function(e3, t5, s4 = 5, o4) {
      (t5 = Object.assign({}, t5)).errMsg = n2;
      const r3 = t5.tempFiles, i2 = r3.length;
      let a2 = 0;
      return new Promise((n3) => {
        for (; a2 < s4; )
          c2();
        function c2() {
          const s5 = a2++;
          if (s5 >= i2)
            return void (!r3.find((e4) => !e4.url && !e4.errMsg) && n3(t5));
          const u2 = r3[s5];
          e3.uploadFile({ filePath: u2.path, cloudPath: u2.cloudPath, fileType: u2.fileType, onUploadProgress(e4) {
            e4.index = s5, e4.tempFile = u2, e4.tempFilePath = u2.path, o4 && o4(e4);
          } }).then((e4) => {
            u2.url = e4.fileID, s5 < i2 && c2();
          }).catch((e4) => {
            u2.errMsg = e4.errMsg || e4.message, s5 < i2 && c2();
          });
        }
      });
    }(e2, t4, 5, o3));
  }
  t2.initChooseAndUploadFile = function(e2) {
    return function(t3 = { type: "all" }) {
      return "image" === t3.type ? r2(e2, function(e3) {
        const { count: t4, sizeType: n3, sourceType: r3 = ["album", "camera"], extension: i2 } = e3;
        return new Promise((e4, a2) => {
          chooseImage({ count: t4, sizeType: n3, sourceType: r3, extension: i2, success(t5) {
            e4(o2(t5, "image"));
          }, fail(e5) {
            a2({ errMsg: e5.errMsg.replace("chooseImage:fail", s2) });
          } });
        });
      }(t3), t3) : "video" === t3.type ? r2(e2, function(e3) {
        const { camera: t4, compressed: n3, maxDuration: r3, sourceType: i2 = ["album", "camera"], extension: a2 } = e3;
        return new Promise((e4, c2) => {
          chooseVideo({ camera: t4, compressed: n3, maxDuration: r3, sourceType: i2, extension: a2, success(t5) {
            const { tempFilePath: n4, duration: s3, size: r4, height: i3, width: a3 } = t5;
            e4(o2({ errMsg: "chooseVideo:ok", tempFilePaths: [n4], tempFiles: [{ name: t5.tempFile && t5.tempFile.name || "", path: n4, size: r4, type: t5.tempFile && t5.tempFile.type || "", width: a3, height: i3, duration: s3, fileType: "video", cloudPath: "" }] }, "video"));
          }, fail(e5) {
            c2({ errMsg: e5.errMsg.replace("chooseVideo:fail", s2) });
          } });
        });
      }(t3), t3) : r2(e2, function(e3) {
        const { count: t4, extension: n3 } = e3;
        return new Promise((e4, r3) => {
          let i2 = chooseFile;
          if ("undefined" != typeof wx && "function" == typeof wx.chooseMessageFile && (i2 = wx.chooseMessageFile), "function" != typeof i2)
            return r3({ errMsg: s2 + " 请指定 type 类型，该平台仅支持选择 image 或 video。" });
          i2({ type: "all", count: t4, extension: n3, success(t5) {
            e4(o2(t5));
          }, fail(e5) {
            r3({ errMsg: e5.errMsg.replace("chooseFile:fail", s2) });
          } });
        });
      }(t3), t3);
    };
  };
}), Qt = n(Gt);
const Zt = "manual";
function en(e) {
  return { props: { localdata: { type: Array, default: () => [] }, options: { type: [Object, Array], default: () => ({}) }, spaceInfo: { type: Object, default: () => ({}) }, collection: { type: [String, Array], default: "" }, action: { type: String, default: "" }, field: { type: String, default: "" }, orderby: { type: String, default: "" }, where: { type: [String, Object], default: "" }, pageData: { type: String, default: "add" }, pageCurrent: { type: Number, default: 1 }, pageSize: { type: Number, default: 20 }, getcount: { type: [Boolean, String], default: false }, gettree: { type: [Boolean, String], default: false }, gettreepath: { type: [Boolean, String], default: false }, startwith: { type: String, default: "" }, limitlevel: { type: Number, default: 10 }, groupby: { type: String, default: "" }, groupField: { type: String, default: "" }, distinct: { type: [Boolean, String], default: false }, foreignKey: { type: String, default: "" }, loadtime: { type: String, default: "auto" }, manual: { type: Boolean, default: false } }, data: () => ({ mixinDatacomLoading: false, mixinDatacomHasMore: false, mixinDatacomResData: [], mixinDatacomErrorMessage: "", mixinDatacomPage: {} }), created() {
    this.mixinDatacomPage = { current: this.pageCurrent, size: this.pageSize, count: 0 }, this.$watch(() => {
      var e2 = [];
      return ["pageCurrent", "pageSize", "localdata", "collection", "action", "field", "orderby", "where", "getont", "getcount", "gettree", "groupby", "groupField", "distinct"].forEach((t2) => {
        e2.push(this[t2]);
      }), e2;
    }, (e2, t2) => {
      if (this.loadtime === Zt)
        return;
      let n2 = false;
      const s2 = [];
      for (let o2 = 2; o2 < e2.length; o2++)
        e2[o2] !== t2[o2] && (s2.push(e2[o2]), n2 = true);
      e2[0] !== t2[0] && (this.mixinDatacomPage.current = this.pageCurrent), this.mixinDatacomPage.size = this.pageSize, this.onMixinDatacomPropsChange(n2, s2);
    });
  }, methods: { onMixinDatacomPropsChange(e2, t2) {
  }, mixinDatacomEasyGet({ getone: e2 = false, success: t2, fail: n2 } = {}) {
    this.mixinDatacomLoading || (this.mixinDatacomLoading = true, this.mixinDatacomErrorMessage = "", this.mixinDatacomGet().then((n3) => {
      this.mixinDatacomLoading = false;
      const { data: s2, count: o2 } = n3.result;
      this.getcount && (this.mixinDatacomPage.count = o2), this.mixinDatacomHasMore = s2.length < this.pageSize;
      const r2 = e2 ? s2.length ? s2[0] : void 0 : s2;
      this.mixinDatacomResData = r2, t2 && t2(r2);
    }).catch((e3) => {
      this.mixinDatacomLoading = false, this.mixinDatacomErrorMessage = e3, n2 && n2(e3);
    }));
  }, mixinDatacomGet(t2 = {}) {
    let n2 = e.database(this.spaceInfo);
    const s2 = t2.action || this.action;
    s2 && (n2 = n2.action(s2));
    const o2 = t2.collection || this.collection;
    n2 = Array.isArray(o2) ? n2.collection(...o2) : n2.collection(o2);
    const r2 = t2.where || this.where;
    r2 && Object.keys(r2).length && (n2 = n2.where(r2));
    const i2 = t2.field || this.field;
    i2 && (n2 = n2.field(i2));
    const a2 = t2.foreignKey || this.foreignKey;
    a2 && (n2 = n2.foreignKey(a2));
    const c2 = t2.groupby || this.groupby;
    c2 && (n2 = n2.groupBy(c2));
    const u2 = t2.groupField || this.groupField;
    u2 && (n2 = n2.groupField(u2));
    true === (void 0 !== t2.distinct ? t2.distinct : this.distinct) && (n2 = n2.distinct());
    const l2 = t2.orderby || this.orderby;
    l2 && (n2 = n2.orderBy(l2));
    const h2 = void 0 !== t2.pageCurrent ? t2.pageCurrent : this.mixinDatacomPage.current, d2 = void 0 !== t2.pageSize ? t2.pageSize : this.mixinDatacomPage.size, f2 = void 0 !== t2.getcount ? t2.getcount : this.getcount, g2 = void 0 !== t2.gettree ? t2.gettree : this.gettree, p = void 0 !== t2.gettreepath ? t2.gettreepath : this.gettreepath, m2 = { getCount: f2 }, y2 = { limitLevel: void 0 !== t2.limitlevel ? t2.limitlevel : this.limitlevel, startWith: void 0 !== t2.startwith ? t2.startwith : this.startwith };
    return g2 && (m2.getTree = y2), p && (m2.getTreePath = y2), n2 = n2.skip(d2 * (h2 - 1)).limit(d2).get(m2), n2;
  } } };
}
function tn(e) {
  return function(t2, n2 = {}) {
    n2 = function(e2, t3 = {}) {
      return e2.customUI = t3.customUI || e2.customUI, Object.assign(e2.loadingOptions, t3.loadingOptions), Object.assign(e2.errorOptions, t3.errorOptions), e2;
    }({ customUI: false, loadingOptions: { title: "加载中...", mask: true }, errorOptions: { type: "modal", retry: false } }, n2);
    const { customUI: s2, loadingOptions: o2, errorOptions: r2 } = n2, i2 = !s2;
    return new Proxy({}, { get: (n3, s3) => async function n4(...c2) {
      let u2;
      i2 && showLoading({ title: o2.title, mask: o2.mask });
      try {
        u2 = await e.callFunction({ name: t2, type: a, data: { method: s3, params: c2 } });
      } catch (e2) {
        u2 = { result: e2 };
      }
      const { errCode: l2, errMsg: h2, newToken: d2 } = u2.result || {};
      if (i2 && hideLoading(), d2 && d2.token && d2.tokenExpired && (st(d2), q(E, { ...d2 })), l2) {
        if (i2)
          if ("toast" === r2.type)
            showToast({ title: h2, icon: "none" });
          else {
            if ("modal" !== r2.type)
              throw new Error(`Invalid errorOptions.type: ${r2.type}`);
            {
              const { confirm: e3 } = await async function({ title: e4, content: t3, showCancel: n5, cancelText: s4, confirmText: o3 } = {}) {
                return new Promise((r3, i3) => {
                  showModal({ title: e4, content: t3, showCancel: n5, cancelText: s4, confirmText: o3, success(e5) {
                    r3(e5);
                  }, fail() {
                    r3({ confirm: false, cancel: true });
                  } });
                });
              }({ title: "提示", content: h2, showCancel: r2.retry, cancelText: "取消", confirmText: r2.retry ? "重试" : "确定" });
              if (r2.retry && e3)
                return n4(...c2);
            }
          }
        const e2 = new M({ code: l2, message: h2, requestId: u2.requestId });
        throw e2.detail = u2.result, q(O, { type: x, content: e2 }), e2;
      }
      return q(O, { type: x, content: u2.result }), u2.result;
    } });
  };
}
function sn(e) {
  if (e.initUniCloudStatus && "rejected" !== e.initUniCloudStatus)
    return;
  let t2 = Promise.resolve();
  var n2;
  n2 = 1, t2 = new Promise((e2, t3) => {
    setTimeout(() => {
      e2();
    }, n2);
  }), e.isReady = false, e.isDefault = false;
  const s2 = e.auth();
  e.initUniCloudStatus = "pending", e.initUniCloud = t2.then(() => s2.getLoginState()).then((e2) => e2 ? Promise.resolve() : s2.signInAnonymously()).then(() => {
    return Promise.resolve();
  }).then(({ address: t3, port: n3 } = {}) => {
    return Promise.resolve();
  }).then(() => {
    e.isReady = true, e.initUniCloudStatus = "fulfilled";
  }).catch((t3) => {
    console.error(t3), e.initUniCloudStatus = "rejected";
  });
}
let on = new class {
  init(e) {
    let t2 = {};
    const n2 = d;
    switch (e.provider) {
      case "tcb":
      case "tencent":
        t2 = et.init(Object.assign(e, { debugLog: n2 }));
        break;
      case "aliyun":
        t2 = J.init(Object.assign(e, { debugLog: n2 }));
        break;
      case "private":
        t2 = it.init(Object.assign(e, { debugLog: n2 }));
        break;
      default:
        throw new Error("未提供正确的provider参数");
    }
    sn(t2), t2.reInit = function() {
      sn(this);
    }, gt(t2), function(e2) {
      const t3 = e2.uploadFile;
      e2.uploadFile = function(e3) {
        return t3.call(this, e3);
      };
    }(t2), It(t2), function(e2) {
      e2.getCurrentUserInfo = Xt, e2.chooseAndUploadFile = Qt.initChooseAndUploadFile(e2), Object.assign(e2, { get mixinDatacom() {
        return en(e2);
      } }), e2.importObject = tn(e2);
    }(t2);
    return ["callFunction", "uploadFile", "deleteFile", "getTempFileURL", "downloadFile", "chooseAndUploadFile"].forEach((e2) => {
      if (!t2[e2])
        return;
      const n3 = t2[e2];
      t2[e2] = function() {
        return t2.reInit(), n3.apply(t2, Array.from(arguments));
      }, t2[e2] = F(t2[e2], e2).bind(t2);
    }), t2.init = this.init, t2;
  }
}();
(() => {
  {
    const e = m;
    let t2 = {};
    if (1 === e.length)
      t2 = e[0], on = on.init(t2), on.isDefault = true;
    else {
      const t3 = ["auth", "callFunction", "uploadFile", "deleteFile", "getTempFileURL", "downloadFile", "database", "getCurrentUSerInfo", "importObject"];
      let n2;
      n2 = e && e.length > 0 ? "应用有多个服务空间，请通过uniCloud.init方法指定要使用的服务空间" : y ? "应用未关联服务空间，请在uniCloud目录右键关联服务空间" : "uni-app cli项目内使用uniCloud需要使用HBuilderX的运行菜单运行项目，且需要在uniCloud目录关联服务空间", t3.forEach((e2) => {
        on[e2] = function() {
          return console.error(n2), Promise.reject(new M({ code: "SYS_ERR", message: n2 }));
        };
      });
    }
    Object.assign(on, { get mixinDatacom() {
      return en(on);
    } }), zt(on), on.addInterceptor = v, on.removeInterceptor = A;
  }
})();
var rn = on;
var config = {
  version: "v2.4.3-20220505",
  yAxisWidth: 15,
  xAxisHeight: 22,
  xAxisTextPadding: 3,
  padding: [10, 10, 10, 10],
  pixelRatio: 1,
  rotate: false,
  fontSize: 13,
  fontColor: "#666666",
  dataPointShape: ["circle", "circle", "circle", "circle"],
  color: ["#1890FF", "#91CB74", "#FAC858", "#EE6666", "#73C0DE", "#3CA272", "#FC8452", "#9A60B4", "#ea7ccc"],
  linearColor: ["#0EE2F8", "#2BDCA8", "#FA7D8D", "#EB88E2", "#2AE3A0", "#0EE2F8", "#EB88E2", "#6773E3", "#F78A85"],
  pieChartLinePadding: 15,
  pieChartTextPadding: 5,
  titleFontSize: 20,
  subtitleFontSize: 15,
  toolTipPadding: 3,
  toolTipBackground: "#000000",
  toolTipOpacity: 0.7,
  toolTipLineHeight: 20,
  radarLabelTextMargin: 13
};
var assign = function(target, ...varArgs) {
  if (target == null) {
    throw new TypeError("[uCharts] Cannot convert undefined or null to object");
  }
  if (!varArgs || varArgs.length <= 0) {
    return target;
  }
  function deepAssign(obj1, obj2) {
    for (let key in obj2) {
      obj1[key] = obj1[key] && obj1[key].toString() === "[object Object]" ? deepAssign(obj1[key], obj2[key]) : obj1[key] = obj2[key];
    }
    return obj1;
  }
  varArgs.forEach((val) => {
    target = deepAssign(target, val);
  });
  return target;
};
var util = {
  toFixed: function toFixed(num, limit) {
    limit = limit || 2;
    if (this.isFloat(num)) {
      num = num.toFixed(limit);
    }
    return num;
  },
  isFloat: function isFloat(num) {
    return num % 1 !== 0;
  },
  approximatelyEqual: function approximatelyEqual(num1, num2) {
    return Math.abs(num1 - num2) < 1e-10;
  },
  isSameSign: function isSameSign(num1, num2) {
    return Math.abs(num1) === num1 && Math.abs(num2) === num2 || Math.abs(num1) !== num1 && Math.abs(num2) !== num2;
  },
  isSameXCoordinateArea: function isSameXCoordinateArea(p1, p2) {
    return this.isSameSign(p1.x, p2.x);
  },
  isCollision: function isCollision(obj1, obj2) {
    obj1.end = {};
    obj1.end.x = obj1.start.x + obj1.width;
    obj1.end.y = obj1.start.y - obj1.height;
    obj2.end = {};
    obj2.end.x = obj2.start.x + obj2.width;
    obj2.end.y = obj2.start.y - obj2.height;
    var flag = obj2.start.x > obj1.end.x || obj2.end.x < obj1.start.x || obj2.end.y > obj1.start.y || obj2.start.y < obj1.end.y;
    return !flag;
  }
};
function hexToRgb(hexValue, opc) {
  var rgx = /^#?([a-f\d])([a-f\d])([a-f\d])$/i;
  var hex = hexValue.replace(rgx, function(m2, r3, g3, b3) {
    return r3 + r3 + g3 + g3 + b3 + b3;
  });
  var rgb = /^#?([a-f\d]{2})([a-f\d]{2})([a-f\d]{2})$/i.exec(hex);
  var r2 = parseInt(rgb[1], 16);
  var g2 = parseInt(rgb[2], 16);
  var b2 = parseInt(rgb[3], 16);
  return "rgba(" + r2 + "," + g2 + "," + b2 + "," + opc + ")";
}
function findRange(num, type, limit) {
  if (isNaN(num)) {
    throw new Error("[uCharts] series数据需为Number格式");
  }
  limit = limit || 10;
  type = type ? type : "upper";
  var multiple = 1;
  while (limit < 1) {
    limit *= 10;
    multiple *= 10;
  }
  if (type === "upper") {
    num = Math.ceil(num * multiple);
  } else {
    num = Math.floor(num * multiple);
  }
  while (num % limit !== 0) {
    if (type === "upper") {
      if (num == num + 1) {
        break;
      }
      num++;
    } else {
      num--;
    }
  }
  return num / multiple;
}
function calCandleMA(dayArr, nameArr, colorArr, kdata) {
  let seriesTemp = [];
  for (let k2 = 0; k2 < dayArr.length; k2++) {
    let seriesItem = {
      data: [],
      name: nameArr[k2],
      color: colorArr[k2]
    };
    for (let i2 = 0, len = kdata.length; i2 < len; i2++) {
      if (i2 < dayArr[k2]) {
        seriesItem.data.push(null);
        continue;
      }
      let sum = 0;
      for (let j2 = 0; j2 < dayArr[k2]; j2++) {
        sum += kdata[i2 - j2][1];
      }
      seriesItem.data.push(+(sum / dayArr[k2]).toFixed(3));
    }
    seriesTemp.push(seriesItem);
  }
  return seriesTemp;
}
function calValidDistance(self, distance, chartData, config2, opts) {
  var dataChartAreaWidth = opts.width - opts.area[1] - opts.area[3];
  var dataChartWidth = chartData.eachSpacing * (opts.chartData.xAxisData.xAxisPoints.length - 1);
  if (opts.type == "mount" && opts.extra && opts.extra.mount && opts.extra.mount.widthRatio && opts.extra.mount.widthRatio > 1) {
    if (opts.extra.mount.widthRatio > 2)
      opts.extra.mount.widthRatio = 2;
    dataChartWidth += (opts.extra.mount.widthRatio - 1) * chartData.eachSpacing;
  }
  var validDistance = distance;
  if (distance >= 0) {
    validDistance = 0;
    self.uevent.trigger("scrollLeft");
    self.scrollOption.position = "left";
    opts.xAxis.scrollPosition = "left";
  } else if (Math.abs(distance) >= dataChartWidth - dataChartAreaWidth) {
    validDistance = dataChartAreaWidth - dataChartWidth;
    self.uevent.trigger("scrollRight");
    self.scrollOption.position = "right";
    opts.xAxis.scrollPosition = "right";
  } else {
    self.scrollOption.position = distance;
    opts.xAxis.scrollPosition = distance;
  }
  return validDistance;
}
function isInAngleRange(angle, startAngle, endAngle) {
  function adjust(angle2) {
    while (angle2 < 0) {
      angle2 += 2 * Math.PI;
    }
    while (angle2 > 2 * Math.PI) {
      angle2 -= 2 * Math.PI;
    }
    return angle2;
  }
  angle = adjust(angle);
  startAngle = adjust(startAngle);
  endAngle = adjust(endAngle);
  if (startAngle > endAngle) {
    endAngle += 2 * Math.PI;
    if (angle < startAngle) {
      angle += 2 * Math.PI;
    }
  }
  return angle >= startAngle && angle <= endAngle;
}
function createCurveControlPoints(points, i2) {
  function isNotMiddlePoint(points2, i3) {
    if (points2[i3 - 1] && points2[i3 + 1]) {
      return points2[i3].y >= Math.max(points2[i3 - 1].y, points2[i3 + 1].y) || points2[i3].y <= Math.min(
        points2[i3 - 1].y,
        points2[i3 + 1].y
      );
    } else {
      return false;
    }
  }
  function isNotMiddlePointX(points2, i3) {
    if (points2[i3 - 1] && points2[i3 + 1]) {
      return points2[i3].x >= Math.max(points2[i3 - 1].x, points2[i3 + 1].x) || points2[i3].x <= Math.min(
        points2[i3 - 1].x,
        points2[i3 + 1].x
      );
    } else {
      return false;
    }
  }
  var a2 = 0.2;
  var b2 = 0.2;
  var pAx = null;
  var pAy = null;
  var pBx = null;
  var pBy = null;
  if (i2 < 1) {
    pAx = points[0].x + (points[1].x - points[0].x) * a2;
    pAy = points[0].y + (points[1].y - points[0].y) * a2;
  } else {
    pAx = points[i2].x + (points[i2 + 1].x - points[i2 - 1].x) * a2;
    pAy = points[i2].y + (points[i2 + 1].y - points[i2 - 1].y) * a2;
  }
  if (i2 > points.length - 3) {
    var last = points.length - 1;
    pBx = points[last].x - (points[last].x - points[last - 1].x) * b2;
    pBy = points[last].y - (points[last].y - points[last - 1].y) * b2;
  } else {
    pBx = points[i2 + 1].x - (points[i2 + 2].x - points[i2].x) * b2;
    pBy = points[i2 + 1].y - (points[i2 + 2].y - points[i2].y) * b2;
  }
  if (isNotMiddlePoint(points, i2 + 1)) {
    pBy = points[i2 + 1].y;
  }
  if (isNotMiddlePoint(points, i2)) {
    pAy = points[i2].y;
  }
  if (isNotMiddlePointX(points, i2 + 1)) {
    pBx = points[i2 + 1].x;
  }
  if (isNotMiddlePointX(points, i2)) {
    pAx = points[i2].x;
  }
  if (pAy >= Math.max(points[i2].y, points[i2 + 1].y) || pAy <= Math.min(points[i2].y, points[i2 + 1].y)) {
    pAy = points[i2].y;
  }
  if (pBy >= Math.max(points[i2].y, points[i2 + 1].y) || pBy <= Math.min(points[i2].y, points[i2 + 1].y)) {
    pBy = points[i2 + 1].y;
  }
  if (pAx >= Math.max(points[i2].x, points[i2 + 1].x) || pAx <= Math.min(points[i2].x, points[i2 + 1].x)) {
    pAx = points[i2].x;
  }
  if (pBx >= Math.max(points[i2].x, points[i2 + 1].x) || pBx <= Math.min(points[i2].x, points[i2 + 1].x)) {
    pBx = points[i2 + 1].x;
  }
  return {
    ctrA: {
      x: pAx,
      y: pAy
    },
    ctrB: {
      x: pBx,
      y: pBy
    }
  };
}
function convertCoordinateOrigin(x2, y2, center) {
  return {
    x: center.x + x2,
    y: center.y - y2
  };
}
function avoidCollision(obj, target) {
  if (target) {
    while (util.isCollision(obj, target)) {
      if (obj.start.x > 0) {
        obj.start.y--;
      } else if (obj.start.x < 0) {
        obj.start.y++;
      } else {
        if (obj.start.y > 0) {
          obj.start.y++;
        } else {
          obj.start.y--;
        }
      }
    }
  }
  return obj;
}
function fixPieSeries(series, opts, config2) {
  let pieSeriesArr = [];
  if (series.length > 0 && series[0].data.constructor.toString().indexOf("Array") > -1) {
    opts._pieSeries_ = series;
    let oldseries = series[0].data;
    for (var i2 = 0; i2 < oldseries.length; i2++) {
      oldseries[i2].formatter = series[0].formatter;
      oldseries[i2].data = oldseries[i2].value;
      pieSeriesArr.push(oldseries[i2]);
    }
    opts.series = pieSeriesArr;
  } else {
    pieSeriesArr = series;
  }
  return pieSeriesArr;
}
function fillSeries(series, opts, config2) {
  var index = 0;
  for (var i2 = 0; i2 < series.length; i2++) {
    let item = series[i2];
    if (!item.color) {
      item.color = config2.color[index];
      index = (index + 1) % config2.color.length;
    }
    if (!item.linearIndex) {
      item.linearIndex = i2;
    }
    if (!item.index) {
      item.index = 0;
    }
    if (!item.type) {
      item.type = opts.type;
    }
    if (typeof item.show == "undefined") {
      item.show = true;
    }
    if (!item.type) {
      item.type = opts.type;
    }
    if (!item.pointShape) {
      item.pointShape = "circle";
    }
    if (!item.legendShape) {
      switch (item.type) {
        case "line":
          item.legendShape = "line";
          break;
        case "column":
        case "bar":
          item.legendShape = "rect";
          break;
        case "area":
        case "mount":
          item.legendShape = "triangle";
          break;
        default:
          item.legendShape = "circle";
      }
    }
  }
  return series;
}
function fillCustomColor(linearType, customColor, series, config2) {
  var newcolor = customColor || [];
  if (linearType == "custom" && newcolor.length == 0) {
    newcolor = config2.linearColor;
  }
  if (linearType == "custom" && newcolor.length < series.length) {
    let chazhi = series.length - newcolor.length;
    for (var i2 = 0; i2 < chazhi; i2++) {
      newcolor.push(config2.linearColor[(i2 + 1) % config2.linearColor.length]);
    }
  }
  return newcolor;
}
function getDataRange(minData, maxData) {
  var limit = 0;
  var range = maxData - minData;
  if (range >= 1e4) {
    limit = 1e3;
  } else if (range >= 1e3) {
    limit = 100;
  } else if (range >= 100) {
    limit = 10;
  } else if (range >= 10) {
    limit = 5;
  } else if (range >= 1) {
    limit = 1;
  } else if (range >= 0.1) {
    limit = 0.1;
  } else if (range >= 0.01) {
    limit = 0.01;
  } else if (range >= 1e-3) {
    limit = 1e-3;
  } else if (range >= 1e-4) {
    limit = 1e-4;
  } else if (range >= 1e-5) {
    limit = 1e-5;
  } else {
    limit = 1e-6;
  }
  return {
    minRange: findRange(minData, "lower", limit),
    maxRange: findRange(maxData, "upper", limit)
  };
}
function measureText(text, fontSize, context) {
  var width = 0;
  text = String(text);
  if (context !== false && context !== void 0 && context.setFontSize && context.measureText) {
    context.setFontSize(fontSize);
    return context.measureText(text).width;
  } else {
    var text = text.split("");
    for (let i2 = 0; i2 < text.length; i2++) {
      let item = text[i2];
      if (/[a-zA-Z]/.test(item)) {
        width += 7;
      } else if (/[0-9]/.test(item)) {
        width += 5.5;
      } else if (/\./.test(item)) {
        width += 2.7;
      } else if (/-/.test(item)) {
        width += 3.25;
      } else if (/:/.test(item)) {
        width += 2.5;
      } else if (/[\u4e00-\u9fa5]/.test(item)) {
        width += 10;
      } else if (/\(|\)/.test(item)) {
        width += 3.73;
      } else if (/\s/.test(item)) {
        width += 2.5;
      } else if (/%/.test(item)) {
        width += 8;
      } else {
        width += 10;
      }
    }
    return width * fontSize / 10;
  }
}
function dataCombine(series) {
  return series.reduce(function(a2, b2) {
    return (a2.data ? a2.data : a2).concat(b2.data);
  }, []);
}
function dataCombineStack(series, len) {
  var sum = new Array(len);
  for (var j2 = 0; j2 < sum.length; j2++) {
    sum[j2] = 0;
  }
  for (var i2 = 0; i2 < series.length; i2++) {
    for (var j2 = 0; j2 < sum.length; j2++) {
      sum[j2] += series[i2].data[j2];
    }
  }
  return series.reduce(function(a2, b2) {
    return (a2.data ? a2.data : a2).concat(b2.data).concat(sum);
  }, []);
}
function getTouches(touches, opts, e) {
  let x2, y2;
  if (touches.clientX) {
    if (opts.rotate) {
      y2 = opts.height - touches.clientX * opts.pix;
      x2 = (touches.pageY - e.currentTarget.offsetTop - opts.height / opts.pix / 2 * (opts.pix - 1)) * opts.pix;
    } else {
      x2 = touches.clientX * opts.pix;
      y2 = (touches.pageY - e.currentTarget.offsetTop - opts.height / opts.pix / 2 * (opts.pix - 1)) * opts.pix;
    }
  } else {
    if (opts.rotate) {
      y2 = opts.height - touches.x * opts.pix;
      x2 = touches.y * opts.pix;
    } else {
      x2 = touches.x * opts.pix;
      y2 = touches.y * opts.pix;
    }
  }
  return {
    x: x2,
    y: y2
  };
}
function getSeriesDataItem(series, index, group) {
  var data = [];
  var newSeries = [];
  var indexIsArr = index.constructor.toString().indexOf("Array") > -1;
  if (indexIsArr) {
    let tempSeries = filterSeries(series);
    for (var i2 = 0; i2 < group.length; i2++) {
      newSeries.push(tempSeries[group[i2]]);
    }
  } else {
    newSeries = series;
  }
  for (let i3 = 0; i3 < newSeries.length; i3++) {
    let item = newSeries[i3];
    let tmpindex = -1;
    if (indexIsArr) {
      tmpindex = index[i3];
    } else {
      tmpindex = index;
    }
    if (item.data[tmpindex] !== null && typeof item.data[tmpindex] !== "undefined" && item.show) {
      let seriesItem = {};
      seriesItem.color = item.color;
      seriesItem.type = item.type;
      seriesItem.style = item.style;
      seriesItem.pointShape = item.pointShape;
      seriesItem.disableLegend = item.disableLegend;
      seriesItem.name = item.name;
      seriesItem.show = item.show;
      seriesItem.data = item.formatter ? item.formatter(item.data[tmpindex]) : item.data[tmpindex];
      data.push(seriesItem);
    }
  }
  return data;
}
function getMaxTextListLength(list, fontSize, context) {
  var lengthList = list.map(function(item) {
    return measureText(item, fontSize, context);
  });
  return Math.max.apply(null, lengthList);
}
function getRadarCoordinateSeries(length) {
  var eachAngle = 2 * Math.PI / length;
  var CoordinateSeries = [];
  for (var i2 = 0; i2 < length; i2++) {
    CoordinateSeries.push(eachAngle * i2);
  }
  return CoordinateSeries.map(function(item) {
    return -1 * item + Math.PI / 2;
  });
}
function getToolTipData(seriesData, opts, index, group, categories) {
  var option = arguments.length > 5 && arguments[5] !== void 0 ? arguments[5] : {};
  var calPoints = opts.chartData.calPoints ? opts.chartData.calPoints : [];
  let points = {};
  if (group.length > 0) {
    let filterPoints = [];
    for (let i2 = 0; i2 < group.length; i2++) {
      filterPoints.push(calPoints[group[i2]]);
    }
    points = filterPoints[0][index[0]];
  } else {
    for (let i2 = 0; i2 < calPoints.length; i2++) {
      if (calPoints[i2][index]) {
        points = calPoints[i2][index];
        break;
      }
    }
  }
  var textList = seriesData.map(function(item) {
    let titleText = null;
    if (opts.categories && opts.categories.length > 0) {
      titleText = categories[index];
    }
    return {
      text: option.formatter ? option.formatter(item, titleText, index, opts) : item.name + ": " + item.data,
      color: item.color
    };
  });
  var offset = {
    x: Math.round(points.x),
    y: Math.round(points.y)
  };
  return {
    textList,
    offset
  };
}
function getMixToolTipData(seriesData, opts, index, categories) {
  var option = arguments.length > 4 && arguments[4] !== void 0 ? arguments[4] : {};
  var points = opts.chartData.xAxisPoints[index] + opts.chartData.eachSpacing / 2;
  var textList = seriesData.map(function(item) {
    return {
      text: option.formatter ? option.formatter(item, categories[index], index, opts) : item.name + ": " + item.data,
      color: item.color,
      disableLegend: item.disableLegend ? true : false
    };
  });
  textList = textList.filter(function(item) {
    if (item.disableLegend !== true) {
      return item;
    }
  });
  var offset = {
    x: Math.round(points),
    y: 0
  };
  return {
    textList,
    offset
  };
}
function getCandleToolTipData(series, seriesData, opts, index, categories, extra) {
  var calPoints = opts.chartData.calPoints;
  let upColor = extra.color.upFill;
  let downColor = extra.color.downFill;
  let color2 = [upColor, upColor, downColor, upColor];
  var textList = [];
  seriesData.map(function(item) {
    if (index == 0) {
      if (item.data[1] - item.data[0] < 0) {
        color2[1] = downColor;
      } else {
        color2[1] = upColor;
      }
    } else {
      if (item.data[0] < series[index - 1][1]) {
        color2[0] = downColor;
      }
      if (item.data[1] < item.data[0]) {
        color2[1] = downColor;
      }
      if (item.data[2] > series[index - 1][1]) {
        color2[2] = upColor;
      }
      if (item.data[3] < series[index - 1][1]) {
        color2[3] = downColor;
      }
    }
    let text1 = {
      text: "开盘：" + item.data[0],
      color: color2[0]
    };
    let text2 = {
      text: "收盘：" + item.data[1],
      color: color2[1]
    };
    let text3 = {
      text: "最低：" + item.data[2],
      color: color2[2]
    };
    let text4 = {
      text: "最高：" + item.data[3],
      color: color2[3]
    };
    textList.push(text1, text2, text3, text4);
  });
  var validCalPoints = [];
  var offset = {
    x: 0,
    y: 0
  };
  for (let i2 = 0; i2 < calPoints.length; i2++) {
    let points = calPoints[i2];
    if (typeof points[index] !== "undefined" && points[index] !== null) {
      validCalPoints.push(points[index]);
    }
  }
  offset.x = Math.round(validCalPoints[0][0].x);
  return {
    textList,
    offset
  };
}
function filterSeries(series) {
  let tempSeries = [];
  for (let i2 = 0; i2 < series.length; i2++) {
    if (series[i2].show == true) {
      tempSeries.push(series[i2]);
    }
  }
  return tempSeries;
}
function findCurrentIndex(currentPoints, calPoints, opts, config2) {
  var offset = arguments.length > 4 && arguments[4] !== void 0 ? arguments[4] : 0;
  var current = { index: -1, group: [] };
  var spacing = opts.chartData.eachSpacing / 2;
  let xAxisPoints = [];
  if (calPoints && calPoints.length > 0) {
    if (!opts.categories) {
      spacing = 0;
    } else {
      for (let i2 = 1; i2 < opts.chartData.xAxisPoints.length; i2++) {
        xAxisPoints.push(opts.chartData.xAxisPoints[i2] - spacing);
      }
      if ((opts.type == "line" || opts.type == "area") && opts.xAxis.boundaryGap == "justify") {
        xAxisPoints = opts.chartData.xAxisPoints;
      }
    }
    if (isInExactChartArea(currentPoints, opts)) {
      if (!opts.categories) {
        let timePoints = Array(calPoints.length);
        for (let i2 = 0; i2 < calPoints.length; i2++) {
          timePoints[i2] = Array(calPoints[i2].length);
          for (let j2 = 0; j2 < calPoints[i2].length; j2++) {
            timePoints[i2][j2] = Math.abs(calPoints[i2][j2].x - currentPoints.x);
          }
        }
        let pointValue = Array(timePoints.length);
        let pointIndex = Array(timePoints.length);
        for (let i2 = 0; i2 < timePoints.length; i2++) {
          pointValue[i2] = Math.min.apply(null, timePoints[i2]);
          pointIndex[i2] = timePoints[i2].indexOf(pointValue[i2]);
        }
        let minValue = Math.min.apply(null, pointValue);
        current.index = [];
        for (let i2 = 0; i2 < pointValue.length; i2++) {
          if (pointValue[i2] == minValue) {
            current.group.push(i2);
            current.index.push(pointIndex[i2]);
          }
        }
      } else {
        xAxisPoints.forEach(function(item, index) {
          if (currentPoints.x + offset + spacing > item) {
            current.index = index;
          }
        });
      }
    }
  }
  return current;
}
function findBarChartCurrentIndex(currentPoints, calPoints, opts, config2) {
  var offset = arguments.length > 4 && arguments[4] !== void 0 ? arguments[4] : 0;
  var current = { index: -1, group: [] };
  var spacing = opts.chartData.eachSpacing / 2;
  let yAxisPoints = opts.chartData.yAxisPoints;
  if (calPoints && calPoints.length > 0) {
    if (isInExactChartArea(currentPoints, opts)) {
      yAxisPoints.forEach(function(item, index) {
        if (currentPoints.y + offset + spacing > item) {
          current.index = index;
        }
      });
    }
  }
  return current;
}
function findLegendIndex(currentPoints, legendData, opts) {
  let currentIndex = -1;
  let gap = 0;
  if (isInExactLegendArea(currentPoints, legendData.area)) {
    let points = legendData.points;
    let index = -1;
    for (let i2 = 0, len = points.length; i2 < len; i2++) {
      let item = points[i2];
      for (let j2 = 0; j2 < item.length; j2++) {
        index += 1;
        let area = item[j2]["area"];
        if (area && currentPoints.x > area[0] - gap && currentPoints.x < area[2] + gap && currentPoints.y > area[1] - gap && currentPoints.y < area[3] + gap) {
          currentIndex = index;
          break;
        }
      }
    }
    return currentIndex;
  }
  return currentIndex;
}
function isInExactLegendArea(currentPoints, area) {
  return currentPoints.x > area.start.x && currentPoints.x < area.end.x && currentPoints.y > area.start.y && currentPoints.y < area.end.y;
}
function isInExactChartArea(currentPoints, opts, config2) {
  return currentPoints.x <= opts.width - opts.area[1] + 10 && currentPoints.x >= opts.area[3] - 10 && currentPoints.y >= opts.area[0] && currentPoints.y <= opts.height - opts.area[2];
}
function findRadarChartCurrentIndex(currentPoints, radarData, count) {
  var eachAngleArea = 2 * Math.PI / count;
  var currentIndex = -1;
  if (isInExactPieChartArea(currentPoints, radarData.center, radarData.radius)) {
    var fixAngle = function fixAngle2(angle2) {
      if (angle2 < 0) {
        angle2 += 2 * Math.PI;
      }
      if (angle2 > 2 * Math.PI) {
        angle2 -= 2 * Math.PI;
      }
      return angle2;
    };
    var angle = Math.atan2(radarData.center.y - currentPoints.y, currentPoints.x - radarData.center.x);
    angle = -1 * angle;
    if (angle < 0) {
      angle += 2 * Math.PI;
    }
    var angleList = radarData.angleList.map(function(item) {
      item = fixAngle(-1 * item);
      return item;
    });
    angleList.forEach(function(item, index) {
      var rangeStart = fixAngle(item - eachAngleArea / 2);
      var rangeEnd = fixAngle(item + eachAngleArea / 2);
      if (rangeEnd < rangeStart) {
        rangeEnd += 2 * Math.PI;
      }
      if (angle >= rangeStart && angle <= rangeEnd || angle + 2 * Math.PI >= rangeStart && angle + 2 * Math.PI <= rangeEnd) {
        currentIndex = index;
      }
    });
  }
  return currentIndex;
}
function findFunnelChartCurrentIndex(currentPoints, funnelData) {
  var currentIndex = -1;
  for (var i2 = 0, len = funnelData.series.length; i2 < len; i2++) {
    var item = funnelData.series[i2];
    if (currentPoints.x > item.funnelArea[0] && currentPoints.x < item.funnelArea[2] && currentPoints.y > item.funnelArea[1] && currentPoints.y < item.funnelArea[3]) {
      currentIndex = i2;
      break;
    }
  }
  return currentIndex;
}
function findWordChartCurrentIndex(currentPoints, wordData) {
  var currentIndex = -1;
  for (var i2 = 0, len = wordData.length; i2 < len; i2++) {
    var item = wordData[i2];
    if (currentPoints.x > item.area[0] && currentPoints.x < item.area[2] && currentPoints.y > item.area[1] && currentPoints.y < item.area[3]) {
      currentIndex = i2;
      break;
    }
  }
  return currentIndex;
}
function findMapChartCurrentIndex(currentPoints, opts) {
  var currentIndex = -1;
  var cData = opts.chartData.mapData;
  var data = opts.series;
  var tmp = pointToCoordinate(currentPoints.y, currentPoints.x, cData.bounds, cData.scale, cData.xoffset, cData.yoffset);
  var poi = [tmp.x, tmp.y];
  for (var i2 = 0, len = data.length; i2 < len; i2++) {
    var item = data[i2].geometry.coordinates;
    if (isPoiWithinPoly(poi, item, opts.chartData.mapData.mercator)) {
      currentIndex = i2;
      break;
    }
  }
  return currentIndex;
}
function findRoseChartCurrentIndex(currentPoints, pieData, opts) {
  var currentIndex = -1;
  var series = getRoseDataPoints(opts._series_, opts.extra.rose.type, pieData.radius, pieData.radius);
  if (pieData && pieData.center && isInExactPieChartArea(currentPoints, pieData.center, pieData.radius)) {
    var angle = Math.atan2(pieData.center.y - currentPoints.y, currentPoints.x - pieData.center.x);
    angle = -angle;
    if (opts.extra.rose && opts.extra.rose.offsetAngle) {
      angle = angle - opts.extra.rose.offsetAngle * Math.PI / 180;
    }
    for (var i2 = 0, len = series.length; i2 < len; i2++) {
      if (isInAngleRange(angle, series[i2]._start_, series[i2]._start_ + series[i2]._rose_proportion_ * 2 * Math.PI)) {
        currentIndex = i2;
        break;
      }
    }
  }
  return currentIndex;
}
function findPieChartCurrentIndex(currentPoints, pieData, opts) {
  var currentIndex = -1;
  var series = getPieDataPoints(pieData.series);
  if (pieData && pieData.center && isInExactPieChartArea(currentPoints, pieData.center, pieData.radius)) {
    var angle = Math.atan2(pieData.center.y - currentPoints.y, currentPoints.x - pieData.center.x);
    angle = -angle;
    if (opts.extra.pie && opts.extra.pie.offsetAngle) {
      angle = angle - opts.extra.pie.offsetAngle * Math.PI / 180;
    }
    if (opts.extra.ring && opts.extra.ring.offsetAngle) {
      angle = angle - opts.extra.ring.offsetAngle * Math.PI / 180;
    }
    for (var i2 = 0, len = series.length; i2 < len; i2++) {
      if (isInAngleRange(angle, series[i2]._start_, series[i2]._start_ + series[i2]._proportion_ * 2 * Math.PI)) {
        currentIndex = i2;
        break;
      }
    }
  }
  return currentIndex;
}
function isInExactPieChartArea(currentPoints, center, radius) {
  return Math.pow(currentPoints.x - center.x, 2) + Math.pow(currentPoints.y - center.y, 2) <= Math.pow(radius, 2);
}
function splitPoints(points, eachSeries) {
  var newPoints = [];
  var items = [];
  points.forEach(function(item, index) {
    if (eachSeries.connectNulls) {
      if (item !== null) {
        items.push(item);
      }
    } else {
      if (item !== null) {
        items.push(item);
      } else {
        if (items.length) {
          newPoints.push(items);
        }
        items = [];
      }
    }
  });
  if (items.length) {
    newPoints.push(items);
  }
  return newPoints;
}
function calLegendData(series, opts, config2, chartData, context) {
  let legendData = {
    area: {
      start: {
        x: 0,
        y: 0
      },
      end: {
        x: 0,
        y: 0
      },
      width: 0,
      height: 0,
      wholeWidth: 0,
      wholeHeight: 0
    },
    points: [],
    widthArr: [],
    heightArr: []
  };
  if (opts.legend.show === false) {
    chartData.legendData = legendData;
    return legendData;
  }
  let padding = opts.legend.padding * opts.pix;
  let margin = opts.legend.margin * opts.pix;
  let fontSize = opts.legend.fontSize ? opts.legend.fontSize * opts.pix : config2.fontSize;
  let shapeWidth = 15 * opts.pix;
  let shapeRight = 5 * opts.pix;
  let lineHeight = Math.max(opts.legend.lineHeight * opts.pix, fontSize);
  if (opts.legend.position == "top" || opts.legend.position == "bottom") {
    let legendList = [];
    let widthCount = 0;
    let widthCountArr = [];
    let currentRow = [];
    for (let i2 = 0; i2 < series.length; i2++) {
      let item = series[i2];
      const legendText = item.legendText ? item.legendText : item.name;
      let itemWidth = shapeWidth + shapeRight + measureText(legendText || "undefined", fontSize, context) + opts.legend.itemGap * opts.pix;
      if (widthCount + itemWidth > opts.width - opts.area[1] - opts.area[3]) {
        legendList.push(currentRow);
        widthCountArr.push(widthCount - opts.legend.itemGap * opts.pix);
        widthCount = itemWidth;
        currentRow = [item];
      } else {
        widthCount += itemWidth;
        currentRow.push(item);
      }
    }
    if (currentRow.length) {
      legendList.push(currentRow);
      widthCountArr.push(widthCount - opts.legend.itemGap * opts.pix);
      legendData.widthArr = widthCountArr;
      let legendWidth = Math.max.apply(null, widthCountArr);
      switch (opts.legend.float) {
        case "left":
          legendData.area.start.x = opts.area[3];
          legendData.area.end.x = opts.area[3] + legendWidth + 2 * padding;
          break;
        case "right":
          legendData.area.start.x = opts.width - opts.area[1] - legendWidth - 2 * padding;
          legendData.area.end.x = opts.width - opts.area[1];
          break;
        default:
          legendData.area.start.x = (opts.width - legendWidth) / 2 - padding;
          legendData.area.end.x = (opts.width + legendWidth) / 2 + padding;
      }
      legendData.area.width = legendWidth + 2 * padding;
      legendData.area.wholeWidth = legendWidth + 2 * padding;
      legendData.area.height = legendList.length * lineHeight + 2 * padding;
      legendData.area.wholeHeight = legendList.length * lineHeight + 2 * padding + 2 * margin;
      legendData.points = legendList;
    }
  } else {
    let len = series.length;
    let maxHeight = opts.height - opts.area[0] - opts.area[2] - 2 * margin - 2 * padding;
    let maxLength = Math.min(Math.floor(maxHeight / lineHeight), len);
    legendData.area.height = maxLength * lineHeight + padding * 2;
    legendData.area.wholeHeight = maxLength * lineHeight + padding * 2;
    switch (opts.legend.float) {
      case "top":
        legendData.area.start.y = opts.area[0] + margin;
        legendData.area.end.y = opts.area[0] + margin + legendData.area.height;
        break;
      case "bottom":
        legendData.area.start.y = opts.height - opts.area[2] - margin - legendData.area.height;
        legendData.area.end.y = opts.height - opts.area[2] - margin;
        break;
      default:
        legendData.area.start.y = (opts.height - legendData.area.height) / 2;
        legendData.area.end.y = (opts.height + legendData.area.height) / 2;
    }
    let lineNum = len % maxLength === 0 ? len / maxLength : Math.floor(len / maxLength + 1);
    let currentRow = [];
    for (let i2 = 0; i2 < lineNum; i2++) {
      let temp = series.slice(i2 * maxLength, i2 * maxLength + maxLength);
      currentRow.push(temp);
    }
    legendData.points = currentRow;
    if (currentRow.length) {
      for (let i2 = 0; i2 < currentRow.length; i2++) {
        let item = currentRow[i2];
        let maxWidth = 0;
        for (let j2 = 0; j2 < item.length; j2++) {
          let itemWidth = shapeWidth + shapeRight + measureText(item[j2].name || "undefined", fontSize, context) + opts.legend.itemGap * opts.pix;
          if (itemWidth > maxWidth) {
            maxWidth = itemWidth;
          }
        }
        legendData.widthArr.push(maxWidth);
        legendData.heightArr.push(item.length * lineHeight + padding * 2);
      }
      let legendWidth = 0;
      for (let i2 = 0; i2 < legendData.widthArr.length; i2++) {
        legendWidth += legendData.widthArr[i2];
      }
      legendData.area.width = legendWidth - opts.legend.itemGap * opts.pix + 2 * padding;
      legendData.area.wholeWidth = legendData.area.width + padding;
    }
  }
  switch (opts.legend.position) {
    case "top":
      legendData.area.start.y = opts.area[0] + margin;
      legendData.area.end.y = opts.area[0] + margin + legendData.area.height;
      break;
    case "bottom":
      legendData.area.start.y = opts.height - opts.area[2] - legendData.area.height - margin;
      legendData.area.end.y = opts.height - opts.area[2] - margin;
      break;
    case "left":
      legendData.area.start.x = opts.area[3];
      legendData.area.end.x = opts.area[3] + legendData.area.width;
      break;
    case "right":
      legendData.area.start.x = opts.width - opts.area[1] - legendData.area.width;
      legendData.area.end.x = opts.width - opts.area[1];
      break;
  }
  chartData.legendData = legendData;
  return legendData;
}
function calCategoriesData(categories, opts, config2, eachSpacing, context) {
  var result = {
    angle: 0,
    xAxisHeight: config2.xAxisHeight
  };
  var fontSize = opts.xAxis.fontSize * opts.pix || config2.fontSize;
  var categoriesTextLenth = categories.map(function(item, index) {
    var xitem = opts.xAxis.formatter ? opts.xAxis.formatter(item, index, opts) : item;
    return measureText(String(xitem), fontSize, context);
  });
  var maxTextLength = Math.max.apply(this, categoriesTextLenth);
  if (opts.xAxis.rotateLabel == true) {
    result.angle = opts.xAxis.rotateAngle * Math.PI / 180;
    let tempHeight = 2 * config2.xAxisTextPadding + Math.abs(maxTextLength * Math.sin(result.angle));
    tempHeight = tempHeight < fontSize + 2 * config2.xAxisTextPadding ? tempHeight + 2 * config2.xAxisTextPadding : tempHeight;
    if (opts.enableScroll == true && opts.xAxis.scrollShow == true) {
      tempHeight += 12 * opts.pix;
    }
    result.xAxisHeight = tempHeight;
  }
  if (opts.xAxis.disabled) {
    result.xAxisHeight = 0;
  }
  return result;
}
function getXAxisTextList(series, opts, config2, stack) {
  var index = arguments.length > 4 && arguments[4] !== void 0 ? arguments[4] : -1;
  var data;
  if (stack == "stack") {
    data = dataCombineStack(series, opts.categories.length);
  } else {
    data = dataCombine(series);
  }
  var sorted = [];
  data = data.filter(function(item) {
    if (typeof item === "object" && item !== null) {
      if (item.constructor.toString().indexOf("Array") > -1) {
        return item !== null;
      } else {
        return item.value !== null;
      }
    } else {
      return item !== null;
    }
  });
  data.map(function(item) {
    if (typeof item === "object") {
      if (item.constructor.toString().indexOf("Array") > -1) {
        if (opts.type == "candle") {
          item.map(function(subitem) {
            sorted.push(subitem);
          });
        } else {
          sorted.push(item[0]);
        }
      } else {
        sorted.push(item.value);
      }
    } else {
      sorted.push(item);
    }
  });
  var minData = 0;
  var maxData = 0;
  if (sorted.length > 0) {
    minData = Math.min.apply(this, sorted);
    maxData = Math.max.apply(this, sorted);
  }
  if (index > -1) {
    if (typeof opts.xAxis.data[index].min === "number") {
      minData = Math.min(opts.xAxis.data[index].min, minData);
    }
    if (typeof opts.xAxis.data[index].max === "number") {
      maxData = Math.max(opts.xAxis.data[index].max, maxData);
    }
  } else {
    if (typeof opts.xAxis.min === "number") {
      minData = Math.min(opts.xAxis.min, minData);
    }
    if (typeof opts.xAxis.max === "number") {
      maxData = Math.max(opts.xAxis.max, maxData);
    }
  }
  if (minData === maxData) {
    var rangeSpan = maxData || 10;
    maxData += rangeSpan;
  }
  var minRange = minData;
  var maxRange = maxData;
  var range = [];
  var eachRange = (maxRange - minRange) / opts.xAxis.splitNumber;
  for (var i2 = 0; i2 <= opts.xAxis.splitNumber; i2++) {
    range.push(minRange + eachRange * i2);
  }
  return range;
}
function calXAxisData(series, opts, config2, context) {
  var columnstyle = assign({}, {
    type: ""
  }, opts.extra.bar);
  var result = {
    angle: 0,
    xAxisHeight: config2.xAxisHeight
  };
  result.ranges = getXAxisTextList(series, opts, config2, columnstyle.type);
  result.rangesFormat = result.ranges.map(function(item) {
    item = util.toFixed(item, 2);
    return item;
  });
  var xAxisScaleValues = result.ranges.map(function(item) {
    item = util.toFixed(item, 2);
    return item;
  });
  result = Object.assign(result, getXAxisPoints(xAxisScaleValues, opts));
  var eachSpacing = result.eachSpacing;
  var textLength = xAxisScaleValues.map(function(item) {
    return measureText(item, opts.xAxis.fontSize * opts.pix || config2.fontSize, context);
  });
  var maxTextLength = Math.max.apply(this, textLength);
  if (maxTextLength + 2 * config2.xAxisTextPadding > eachSpacing) {
    result.angle = 45 * Math.PI / 180;
    result.xAxisHeight = 2 * config2.xAxisTextPadding + maxTextLength * Math.sin(result.angle);
  }
  if (opts.xAxis.disabled === true) {
    result.xAxisHeight = 0;
  }
  return result;
}
function getRadarDataPoints(angleList, center, radius, series, opts) {
  var process = arguments.length > 5 && arguments[5] !== void 0 ? arguments[5] : 1;
  var radarOption = opts.extra.radar || {};
  radarOption.max = radarOption.max || 0;
  var maxData = Math.max(radarOption.max, Math.max.apply(null, dataCombine(series)));
  var data = [];
  for (let i2 = 0; i2 < series.length; i2++) {
    let each = series[i2];
    let listItem = {};
    listItem.color = each.color;
    listItem.legendShape = each.legendShape;
    listItem.pointShape = each.pointShape;
    listItem.data = [];
    each.data.forEach(function(item, index) {
      let tmp = {};
      tmp.angle = angleList[index];
      tmp.proportion = item / maxData;
      tmp.value = item;
      tmp.position = convertCoordinateOrigin(radius * tmp.proportion * process * Math.cos(tmp.angle), radius * tmp.proportion * process * Math.sin(tmp.angle), center);
      listItem.data.push(tmp);
    });
    data.push(listItem);
  }
  return data;
}
function getPieDataPoints(series, radius) {
  var process = arguments.length > 2 && arguments[2] !== void 0 ? arguments[2] : 1;
  var count = 0;
  var _start_ = 0;
  for (let i2 = 0; i2 < series.length; i2++) {
    let item = series[i2];
    item.data = item.data === null ? 0 : item.data;
    count += item.data;
  }
  for (let i2 = 0; i2 < series.length; i2++) {
    let item = series[i2];
    item.data = item.data === null ? 0 : item.data;
    if (count === 0) {
      item._proportion_ = 1 / series.length * process;
    } else {
      item._proportion_ = item.data / count * process;
    }
    item._radius_ = radius;
  }
  for (let i2 = 0; i2 < series.length; i2++) {
    let item = series[i2];
    item._start_ = _start_;
    _start_ += 2 * item._proportion_ * Math.PI;
  }
  return series;
}
function getFunnelDataPoints(series, radius, type, eachSpacing) {
  var process = arguments.length > 4 && arguments[4] !== void 0 ? arguments[4] : 1;
  series = series.sort(function(a2, b2) {
    return parseInt(b2.data) - parseInt(a2.data);
  });
  for (let i2 = 0; i2 < series.length; i2++) {
    if (type == "funnel") {
      series[i2].radius = series[i2].data / series[0].data * radius * process;
    } else {
      series[i2].radius = eachSpacing * (series.length - i2) / (eachSpacing * series.length) * radius * process;
    }
    series[i2]._proportion_ = series[i2].data / series[0].data;
  }
  if (type !== "pyramid") {
    series.reverse();
  }
  return series;
}
function getRoseDataPoints(series, type, minRadius, radius) {
  var process = arguments.length > 4 && arguments[4] !== void 0 ? arguments[4] : 1;
  var count = 0;
  var _start_ = 0;
  var dataArr = [];
  for (let i2 = 0; i2 < series.length; i2++) {
    let item = series[i2];
    item.data = item.data === null ? 0 : item.data;
    count += item.data;
    dataArr.push(item.data);
  }
  var minData = Math.min.apply(null, dataArr);
  var maxData = Math.max.apply(null, dataArr);
  var radiusLength = radius - minRadius;
  for (let i2 = 0; i2 < series.length; i2++) {
    let item = series[i2];
    item.data = item.data === null ? 0 : item.data;
    if (count === 0) {
      item._proportion_ = 1 / series.length * process;
      item._rose_proportion_ = 1 / series.length * process;
    } else {
      item._proportion_ = item.data / count * process;
      if (type == "area") {
        item._rose_proportion_ = 1 / series.length * process;
      } else {
        item._rose_proportion_ = item.data / count * process;
      }
    }
    item._radius_ = minRadius + radiusLength * ((item.data - minData) / (maxData - minData)) || radius;
  }
  for (let i2 = 0; i2 < series.length; i2++) {
    let item = series[i2];
    item._start_ = _start_;
    _start_ += 2 * item._rose_proportion_ * Math.PI;
  }
  return series;
}
function getArcbarDataPoints(series, arcbarOption) {
  var process = arguments.length > 2 && arguments[2] !== void 0 ? arguments[2] : 1;
  if (process == 1) {
    process = 0.999999;
  }
  for (let i2 = 0; i2 < series.length; i2++) {
    let item = series[i2];
    item.data = item.data === null ? 0 : item.data;
    let totalAngle;
    if (arcbarOption.type == "circle") {
      totalAngle = 2;
    } else {
      if (arcbarOption.endAngle < arcbarOption.startAngle) {
        totalAngle = 2 + arcbarOption.endAngle - arcbarOption.startAngle;
      } else {
        totalAngle = arcbarOption.startAngle - arcbarOption.endAngle;
      }
    }
    item._proportion_ = totalAngle * item.data * process + arcbarOption.startAngle;
    if (item._proportion_ >= 2) {
      item._proportion_ = item._proportion_ % 2;
    }
  }
  return series;
}
function getGaugeArcbarDataPoints(series, arcbarOption) {
  var process = arguments.length > 2 && arguments[2] !== void 0 ? arguments[2] : 1;
  if (process == 1) {
    process = 0.999999;
  }
  for (let i2 = 0; i2 < series.length; i2++) {
    let item = series[i2];
    item.data = item.data === null ? 0 : item.data;
    let totalAngle;
    if (arcbarOption.type == "circle") {
      totalAngle = 2;
    } else {
      if (arcbarOption.endAngle < arcbarOption.startAngle) {
        totalAngle = 2 + arcbarOption.endAngle - arcbarOption.startAngle;
      } else {
        totalAngle = arcbarOption.startAngle - arcbarOption.endAngle;
      }
    }
    item._proportion_ = totalAngle * item.data * process + arcbarOption.startAngle;
    if (item._proportion_ >= 2) {
      item._proportion_ = item._proportion_ % 2;
    }
  }
  return series;
}
function getGaugeAxisPoints(categories, startAngle, endAngle) {
  let totalAngle = startAngle - endAngle + 1;
  let tempStartAngle = startAngle;
  for (let i2 = 0; i2 < categories.length; i2++) {
    categories[i2].value = categories[i2].value === null ? 0 : categories[i2].value;
    categories[i2]._startAngle_ = tempStartAngle;
    categories[i2]._endAngle_ = totalAngle * categories[i2].value + startAngle;
    if (categories[i2]._endAngle_ >= 2) {
      categories[i2]._endAngle_ = categories[i2]._endAngle_ % 2;
    }
    tempStartAngle = categories[i2]._endAngle_;
  }
  return categories;
}
function getGaugeDataPoints(series, categories, gaugeOption) {
  let process = arguments.length > 3 && arguments[3] !== void 0 ? arguments[3] : 1;
  for (let i2 = 0; i2 < series.length; i2++) {
    let item = series[i2];
    item.data = item.data === null ? 0 : item.data;
    if (gaugeOption.pointer.color == "auto") {
      for (let i3 = 0; i3 < categories.length; i3++) {
        if (item.data <= categories[i3].value) {
          item.color = categories[i3].color;
          break;
        }
      }
    } else {
      item.color = gaugeOption.pointer.color;
    }
    let totalAngle = gaugeOption.startAngle - gaugeOption.endAngle + 1;
    item._endAngle_ = totalAngle * item.data + gaugeOption.startAngle;
    item._oldAngle_ = gaugeOption.oldAngle;
    if (gaugeOption.oldAngle < gaugeOption.endAngle) {
      item._oldAngle_ += 2;
    }
    if (item.data >= gaugeOption.oldData) {
      item._proportion_ = (item._endAngle_ - item._oldAngle_) * process + gaugeOption.oldAngle;
    } else {
      item._proportion_ = item._oldAngle_ - (item._oldAngle_ - item._endAngle_) * process;
    }
    if (item._proportion_ >= 2) {
      item._proportion_ = item._proportion_ % 2;
    }
  }
  return series;
}
function getPieTextMaxLength(series, config2, context, opts) {
  series = getPieDataPoints(series);
  let maxLength = 0;
  for (let i2 = 0; i2 < series.length; i2++) {
    let item = series[i2];
    let text = item.formatter ? item.formatter(+item._proportion_.toFixed(2)) : util.toFixed(item._proportion_ * 100) + "%";
    maxLength = Math.max(maxLength, measureText(text, item.textSize * opts.pix || config2.fontSize, context));
  }
  return maxLength;
}
function fixColumeData(points, eachSpacing, columnLen, index, config2, opts) {
  return points.map(function(item) {
    if (item === null) {
      return null;
    }
    var seriesGap = 0;
    var categoryGap = 0;
    if (opts.type == "mix") {
      seriesGap = opts.extra.mix.column.seriesGap * opts.pix || 0;
      categoryGap = opts.extra.mix.column.categoryGap * opts.pix || 0;
    } else {
      seriesGap = opts.extra.column.seriesGap * opts.pix || 0;
      categoryGap = opts.extra.column.categoryGap * opts.pix || 0;
    }
    seriesGap = Math.min(seriesGap, eachSpacing / columnLen);
    categoryGap = Math.min(categoryGap, eachSpacing / columnLen);
    item.width = Math.ceil((eachSpacing - 2 * categoryGap - seriesGap * (columnLen - 1)) / columnLen);
    if (opts.extra.mix && opts.extra.mix.column.width && +opts.extra.mix.column.width > 0) {
      item.width = Math.min(item.width, +opts.extra.mix.column.width * opts.pix);
    }
    if (opts.extra.column && opts.extra.column.width && +opts.extra.column.width > 0) {
      item.width = Math.min(item.width, +opts.extra.column.width * opts.pix);
    }
    if (item.width <= 0) {
      item.width = 1;
    }
    item.x += (index + 0.5 - columnLen / 2) * (item.width + seriesGap);
    return item;
  });
}
function fixBarData(points, eachSpacing, columnLen, index, config2, opts) {
  return points.map(function(item) {
    if (item === null) {
      return null;
    }
    var seriesGap = 0;
    var categoryGap = 0;
    seriesGap = opts.extra.bar.seriesGap * opts.pix || 0;
    categoryGap = opts.extra.bar.categoryGap * opts.pix || 0;
    seriesGap = Math.min(seriesGap, eachSpacing / columnLen);
    categoryGap = Math.min(categoryGap, eachSpacing / columnLen);
    item.width = Math.ceil((eachSpacing - 2 * categoryGap - seriesGap * (columnLen - 1)) / columnLen);
    if (opts.extra.bar && opts.extra.bar.width && +opts.extra.bar.width > 0) {
      item.width = Math.min(item.width, +opts.extra.bar.width * opts.pix);
    }
    if (item.width <= 0) {
      item.width = 1;
    }
    item.y += (index + 0.5 - columnLen / 2) * (item.width + seriesGap);
    return item;
  });
}
function fixColumeMeterData(points, eachSpacing, columnLen, index, config2, opts, border) {
  var categoryGap = opts.extra.column.categoryGap * opts.pix || 0;
  return points.map(function(item) {
    if (item === null) {
      return null;
    }
    item.width = eachSpacing - 2 * categoryGap;
    if (opts.extra.column && opts.extra.column.width && +opts.extra.column.width > 0) {
      item.width = Math.min(item.width, +opts.extra.column.width * opts.pix);
    }
    if (index > 0) {
      item.width -= border;
    }
    return item;
  });
}
function fixColumeStackData(points, eachSpacing, columnLen, index, config2, opts, series) {
  var categoryGap = opts.extra.column.categoryGap * opts.pix || 0;
  return points.map(function(item, indexn) {
    if (item === null) {
      return null;
    }
    item.width = Math.ceil(eachSpacing - 2 * categoryGap);
    if (opts.extra.column && opts.extra.column.width && +opts.extra.column.width > 0) {
      item.width = Math.min(item.width, +opts.extra.column.width * opts.pix);
    }
    if (item.width <= 0) {
      item.width = 1;
    }
    return item;
  });
}
function fixBarStackData(points, eachSpacing, columnLen, index, config2, opts, series) {
  var categoryGap = opts.extra.bar.categoryGap * opts.pix || 0;
  return points.map(function(item, indexn) {
    if (item === null) {
      return null;
    }
    item.width = Math.ceil(eachSpacing - 2 * categoryGap);
    if (opts.extra.bar && opts.extra.bar.width && +opts.extra.bar.width > 0) {
      item.width = Math.min(item.width, +opts.extra.bar.width * opts.pix);
    }
    if (item.width <= 0) {
      item.width = 1;
    }
    return item;
  });
}
function getXAxisPoints(categories, opts, config2) {
  var spacingValid = opts.width - opts.area[1] - opts.area[3];
  var dataCount = opts.enableScroll ? Math.min(opts.xAxis.itemCount, categories.length) : categories.length;
  if ((opts.type == "line" || opts.type == "area" || opts.type == "scatter" || opts.type == "bubble" || opts.type == "bar") && dataCount > 1 && opts.xAxis.boundaryGap == "justify") {
    dataCount -= 1;
  }
  var widthRatio = 0;
  if (opts.type == "mount" && opts.extra && opts.extra.mount && opts.extra.mount.widthRatio && opts.extra.mount.widthRatio > 1) {
    if (opts.extra.mount.widthRatio > 2)
      opts.extra.mount.widthRatio = 2;
    widthRatio = opts.extra.mount.widthRatio - 1;
    dataCount += widthRatio;
  }
  var eachSpacing = spacingValid / dataCount;
  var xAxisPoints = [];
  var startX = opts.area[3];
  var endX = opts.width - opts.area[1];
  categories.forEach(function(item, index) {
    xAxisPoints.push(startX + widthRatio / 2 * eachSpacing + index * eachSpacing);
  });
  if (opts.xAxis.boundaryGap !== "justify") {
    if (opts.enableScroll === true) {
      xAxisPoints.push(startX + widthRatio * eachSpacing + categories.length * eachSpacing);
    } else {
      xAxisPoints.push(endX);
    }
  }
  return {
    xAxisPoints,
    startX,
    endX,
    eachSpacing
  };
}
function getCandleDataPoints(data, minRange, maxRange, xAxisPoints, eachSpacing, opts, config2) {
  var process = arguments.length > 7 && arguments[7] !== void 0 ? arguments[7] : 1;
  var points = [];
  var validHeight = opts.height - opts.area[0] - opts.area[2];
  data.forEach(function(item, index) {
    if (item === null) {
      points.push(null);
    } else {
      var cPoints = [];
      item.forEach(function(items, indexs) {
        var point = {};
        point.x = xAxisPoints[index] + Math.round(eachSpacing / 2);
        var value = items.value || items;
        var height = validHeight * (value - minRange) / (maxRange - minRange);
        height *= process;
        point.y = opts.height - Math.round(height) - opts.area[2];
        cPoints.push(point);
      });
      points.push(cPoints);
    }
  });
  return points;
}
function getDataPoints(data, minRange, maxRange, xAxisPoints, eachSpacing, opts, config2) {
  var process = arguments.length > 7 && arguments[7] !== void 0 ? arguments[7] : 1;
  var boundaryGap = "center";
  if (opts.type == "line" || opts.type == "area" || opts.type == "scatter" || opts.type == "bubble") {
    boundaryGap = opts.xAxis.boundaryGap;
  }
  var points = [];
  var validHeight = opts.height - opts.area[0] - opts.area[2];
  var validWidth = opts.width - opts.area[1] - opts.area[3];
  data.forEach(function(item, index) {
    if (item === null) {
      points.push(null);
    } else {
      var point = {};
      point.color = item.color;
      point.x = xAxisPoints[index];
      var value = item;
      if (typeof item === "object" && item !== null) {
        if (item.constructor.toString().indexOf("Array") > -1) {
          let xranges, xminRange, xmaxRange;
          xranges = [].concat(opts.chartData.xAxisData.ranges);
          xminRange = xranges.shift();
          xmaxRange = xranges.pop();
          value = item[1];
          point.x = opts.area[3] + validWidth * (item[0] - xminRange) / (xmaxRange - xminRange);
          if (opts.type == "bubble") {
            point.r = item[2];
            point.t = item[3];
          }
        } else {
          value = item.value;
        }
      }
      if (boundaryGap == "center") {
        point.x += eachSpacing / 2;
      }
      var height = validHeight * (value - minRange) / (maxRange - minRange);
      height *= process;
      point.y = opts.height - height - opts.area[2];
      points.push(point);
    }
  });
  return points;
}
function getMountDataPoints(series, minRange, maxRange, xAxisPoints, eachSpacing, opts, mountOption) {
  var process = arguments.length > 7 && arguments[7] !== void 0 ? arguments[7] : 1;
  var points = [];
  var validHeight = opts.height - opts.area[0] - opts.area[2];
  opts.width - opts.area[1] - opts.area[3];
  var mountWidth = eachSpacing * mountOption.widthRatio;
  series.forEach(function(item, index) {
    if (item === null) {
      points.push(null);
    } else {
      var point = {};
      point.color = item.color;
      point.x = xAxisPoints[index];
      point.x += eachSpacing / 2;
      var value = item.data;
      var height = validHeight * (value - minRange) / (maxRange - minRange);
      height *= process;
      point.y = opts.height - height - opts.area[2];
      point.value = value;
      point.width = mountWidth;
      points.push(point);
    }
  });
  return points;
}
function getBarDataPoints(data, minRange, maxRange, yAxisPoints, eachSpacing, opts, config2) {
  var process = arguments.length > 7 && arguments[7] !== void 0 ? arguments[7] : 1;
  var points = [];
  opts.height - opts.area[0] - opts.area[2];
  var validWidth = opts.width - opts.area[1] - opts.area[3];
  data.forEach(function(item, index) {
    if (item === null) {
      points.push(null);
    } else {
      var point = {};
      point.color = item.color;
      point.y = yAxisPoints[index];
      var value = item;
      if (typeof item === "object" && item !== null) {
        value = item.value;
      }
      var height = validWidth * (value - minRange) / (maxRange - minRange);
      height *= process;
      point.height = height;
      point.value = value;
      point.x = height + opts.area[3];
      points.push(point);
    }
  });
  return points;
}
function getStackDataPoints(data, minRange, maxRange, xAxisPoints, eachSpacing, opts, config2, seriesIndex, stackSeries) {
  var process = arguments.length > 9 && arguments[9] !== void 0 ? arguments[9] : 1;
  var points = [];
  var validHeight = opts.height - opts.area[0] - opts.area[2];
  data.forEach(function(item, index) {
    if (item === null) {
      points.push(null);
    } else {
      var point = {};
      point.color = item.color;
      point.x = xAxisPoints[index] + Math.round(eachSpacing / 2);
      if (seriesIndex > 0) {
        var value = 0;
        for (let i2 = 0; i2 <= seriesIndex; i2++) {
          value += stackSeries[i2].data[index];
        }
        var value0 = value - item;
        var height = validHeight * (value - minRange) / (maxRange - minRange);
        var height0 = validHeight * (value0 - minRange) / (maxRange - minRange);
      } else {
        var value = item;
        var height = validHeight * (value - minRange) / (maxRange - minRange);
        var height0 = 0;
      }
      var heightc = height0;
      height *= process;
      heightc *= process;
      point.y = opts.height - Math.round(height) - opts.area[2];
      point.y0 = opts.height - Math.round(heightc) - opts.area[2];
      points.push(point);
    }
  });
  return points;
}
function getBarStackDataPoints(data, minRange, maxRange, yAxisPoints, eachSpacing, opts, config2, seriesIndex, stackSeries) {
  var process = arguments.length > 9 && arguments[9] !== void 0 ? arguments[9] : 1;
  var points = [];
  var validHeight = opts.width - opts.area[1] - opts.area[3];
  data.forEach(function(item, index) {
    if (item === null) {
      points.push(null);
    } else {
      var point = {};
      point.color = item.color;
      point.y = yAxisPoints[index];
      if (seriesIndex > 0) {
        var value = 0;
        for (let i2 = 0; i2 <= seriesIndex; i2++) {
          value += stackSeries[i2].data[index];
        }
        var value0 = value - item;
        var height = validHeight * (value - minRange) / (maxRange - minRange);
        var height0 = validHeight * (value0 - minRange) / (maxRange - minRange);
      } else {
        var value = item;
        var height = validHeight * (value - minRange) / (maxRange - minRange);
        var height0 = 0;
      }
      var heightc = height0;
      height *= process;
      heightc *= process;
      point.height = height - heightc;
      point.x = opts.area[3] + height;
      point.x0 = opts.area[3] + heightc;
      points.push(point);
    }
  });
  return points;
}
function getYAxisTextList(series, opts, config2, stack, yData) {
  var data;
  if (stack == "stack") {
    data = dataCombineStack(series, opts.categories.length);
  } else {
    data = dataCombine(series);
  }
  var sorted = [];
  data = data.filter(function(item) {
    if (typeof item === "object" && item !== null) {
      if (item.constructor.toString().indexOf("Array") > -1) {
        return item !== null;
      } else {
        return item.value !== null;
      }
    } else {
      return item !== null;
    }
  });
  data.map(function(item) {
    if (typeof item === "object") {
      if (item.constructor.toString().indexOf("Array") > -1) {
        if (opts.type == "candle") {
          item.map(function(subitem) {
            sorted.push(subitem);
          });
        } else {
          sorted.push(item[1]);
        }
      } else {
        sorted.push(item.value);
      }
    } else {
      sorted.push(item);
    }
  });
  var minData = yData.min || 0;
  var maxData = yData.max || 0;
  if (sorted.length > 0) {
    minData = Math.min.apply(this, sorted);
    maxData = Math.max.apply(this, sorted);
  }
  if (minData === maxData) {
    if (maxData == 0) {
      maxData = 10;
    } else {
      minData = 0;
    }
  }
  var dataRange = getDataRange(minData, maxData);
  var minRange = yData.min === void 0 || yData.min === null ? dataRange.minRange : yData.min;
  var maxRange = yData.max === void 0 || yData.max === null ? dataRange.maxRange : yData.max;
  var range = [];
  var eachRange = (maxRange - minRange) / opts.yAxis.splitNumber;
  for (var i2 = 0; i2 <= opts.yAxis.splitNumber; i2++) {
    range.push(minRange + eachRange * i2);
  }
  return range.reverse();
}
function calYAxisData(series, opts, config2, context) {
  var columnstyle = assign({}, {
    type: ""
  }, opts.extra.column);
  var YLength = opts.yAxis.data.length;
  var newSeries = new Array(YLength);
  if (YLength > 0) {
    for (let i2 = 0; i2 < YLength; i2++) {
      newSeries[i2] = [];
      for (let j2 = 0; j2 < series.length; j2++) {
        if (series[j2].index == i2) {
          newSeries[i2].push(series[j2]);
        }
      }
    }
    var rangesArr = new Array(YLength);
    var rangesFormatArr = new Array(YLength);
    var yAxisWidthArr = new Array(YLength);
    for (let i2 = 0; i2 < YLength; i2++) {
      let yData = opts.yAxis.data[i2];
      if (opts.yAxis.disabled == true) {
        yData.disabled = true;
      }
      if (yData.type === "categories") {
        if (!yData.formatter) {
          yData.formatter = (val, index, opts2) => {
            return val + (yData.unit || "");
          };
        }
        yData.categories = yData.categories || opts.categories;
        rangesArr[i2] = yData.categories;
      } else {
        if (!yData.formatter) {
          yData.formatter = (val, index, opts2) => {
            return val.toFixed(yData.tofix) + (yData.unit || "");
          };
        }
        rangesArr[i2] = getYAxisTextList(newSeries[i2], opts, config2, columnstyle.type, yData);
      }
      let yAxisFontSizes = yData.fontSize * opts.pix || config2.fontSize;
      yAxisWidthArr[i2] = {
        position: yData.position ? yData.position : "left",
        width: 0
      };
      rangesFormatArr[i2] = rangesArr[i2].map(function(items, index) {
        items = yData.formatter(items, index, opts);
        yAxisWidthArr[i2].width = Math.max(yAxisWidthArr[i2].width, measureText(items, yAxisFontSizes, context) + 5);
        return items;
      });
      let calibration = yData.calibration ? 4 * opts.pix : 0;
      yAxisWidthArr[i2].width += calibration + 3 * opts.pix;
      if (yData.disabled === true) {
        yAxisWidthArr[i2].width = 0;
      }
    }
  } else {
    var rangesArr = new Array(1);
    var rangesFormatArr = new Array(1);
    var yAxisWidthArr = new Array(1);
    if (opts.type === "bar") {
      rangesArr[0] = opts.categories;
      if (!opts.yAxis.formatter) {
        opts.yAxis.formatter = (val, index, opts2) => {
          return val + (opts2.yAxis.unit || "");
        };
      }
    } else {
      if (!opts.yAxis.formatter) {
        opts.yAxis.formatter = (val, index, opts2) => {
          return val.toFixed(opts2.yAxis.tofix) + (opts2.yAxis.unit || "");
        };
      }
      rangesArr[0] = getYAxisTextList(series, opts, config2, columnstyle.type, {});
    }
    yAxisWidthArr[0] = {
      position: "left",
      width: 0
    };
    var yAxisFontSize = opts.yAxis.fontSize * opts.pix || config2.fontSize;
    rangesFormatArr[0] = rangesArr[0].map(function(item, index) {
      item = opts.yAxis.formatter(item, index, opts);
      yAxisWidthArr[0].width = Math.max(yAxisWidthArr[0].width, measureText(item, yAxisFontSize, context) + 5);
      return item;
    });
    yAxisWidthArr[0].width += 3 * opts.pix;
    if (opts.yAxis.disabled === true) {
      yAxisWidthArr[0] = {
        position: "left",
        width: 0
      };
      opts.yAxis.data[0] = {
        disabled: true
      };
    } else {
      opts.yAxis.data[0] = {
        disabled: false,
        position: "left",
        max: opts.yAxis.max,
        min: opts.yAxis.min,
        formatter: opts.yAxis.formatter
      };
      if (opts.type === "bar") {
        opts.yAxis.data[0].categories = opts.categories;
        opts.yAxis.data[0].type = "categories";
      }
    }
  }
  return {
    rangesFormat: rangesFormatArr,
    ranges: rangesArr,
    yAxisWidth: yAxisWidthArr
  };
}
function calTooltipYAxisData(point, series, opts, config2, eachSpacing) {
  let ranges = [].concat(opts.chartData.yAxisData.ranges);
  let spacingValid = opts.height - opts.area[0] - opts.area[2];
  let minAxis = opts.area[0];
  let items = [];
  for (let i2 = 0; i2 < ranges.length; i2++) {
    let maxVal = ranges[i2].shift();
    let minVal = ranges[i2].pop();
    let item = maxVal - (maxVal - minVal) * (point - minAxis) / spacingValid;
    item = opts.yAxis.data[i2].formatter ? opts.yAxis.data[i2].formatter(item) : item.toFixed(0);
    items.push(String(item));
  }
  return items;
}
function calMarkLineData(points, opts) {
  let minRange, maxRange;
  let spacingValid = opts.height - opts.area[0] - opts.area[2];
  for (let i2 = 0; i2 < points.length; i2++) {
    points[i2].yAxisIndex = points[i2].yAxisIndex ? points[i2].yAxisIndex : 0;
    let range = [].concat(opts.chartData.yAxisData.ranges[points[i2].yAxisIndex]);
    minRange = range.pop();
    maxRange = range.shift();
    let height = spacingValid * (points[i2].value - minRange) / (maxRange - minRange);
    points[i2].y = opts.height - Math.round(height) - opts.area[2];
  }
  return points;
}
function contextRotate(context, opts) {
  if (opts.rotateLock !== true) {
    context.translate(opts.height, 0);
    context.rotate(90 * Math.PI / 180);
  } else if (opts._rotate_ !== true) {
    context.translate(opts.height, 0);
    context.rotate(90 * Math.PI / 180);
    opts._rotate_ = true;
  }
}
function drawPointShape(points, color2, shape, context, opts) {
  context.beginPath();
  if (opts.dataPointShapeType == "hollow") {
    context.setStrokeStyle(color2);
    context.setFillStyle(opts.background);
    context.setLineWidth(2 * opts.pix);
  } else {
    context.setStrokeStyle("#ffffff");
    context.setFillStyle(color2);
    context.setLineWidth(1 * opts.pix);
  }
  if (shape === "diamond") {
    points.forEach(function(item, index) {
      if (item !== null) {
        context.moveTo(item.x, item.y - 4.5);
        context.lineTo(item.x - 4.5, item.y);
        context.lineTo(item.x, item.y + 4.5);
        context.lineTo(item.x + 4.5, item.y);
        context.lineTo(item.x, item.y - 4.5);
      }
    });
  } else if (shape === "circle") {
    points.forEach(function(item, index) {
      if (item !== null) {
        context.moveTo(item.x + 2.5 * opts.pix, item.y);
        context.arc(item.x, item.y, 3 * opts.pix, 0, 2 * Math.PI, false);
      }
    });
  } else if (shape === "square") {
    points.forEach(function(item, index) {
      if (item !== null) {
        context.moveTo(item.x - 3.5, item.y - 3.5);
        context.rect(item.x - 3.5, item.y - 3.5, 7, 7);
      }
    });
  } else if (shape === "triangle") {
    points.forEach(function(item, index) {
      if (item !== null) {
        context.moveTo(item.x, item.y - 4.5);
        context.lineTo(item.x - 4.5, item.y + 4.5);
        context.lineTo(item.x + 4.5, item.y + 4.5);
        context.lineTo(item.x, item.y - 4.5);
      }
    });
  } else if (shape === "triangle") {
    return;
  }
  context.closePath();
  context.fill();
  context.stroke();
}
function drawRingTitle(opts, config2, context, center) {
  var titlefontSize = opts.title.fontSize || config2.titleFontSize;
  var subtitlefontSize = opts.subtitle.fontSize || config2.subtitleFontSize;
  var title = opts.title.name || "";
  var subtitle = opts.subtitle.name || "";
  var titleFontColor = opts.title.color || opts.fontColor;
  var subtitleFontColor = opts.subtitle.color || opts.fontColor;
  var titleHeight = title ? titlefontSize : 0;
  var subtitleHeight = subtitle ? subtitlefontSize : 0;
  var margin = 5;
  if (subtitle) {
    var textWidth = measureText(subtitle, subtitlefontSize * opts.pix, context);
    var startX = center.x - textWidth / 2 + (opts.subtitle.offsetX || 0) * opts.pix;
    var startY = center.y + subtitlefontSize * opts.pix / 2 + (opts.subtitle.offsetY || 0) * opts.pix;
    if (title) {
      startY += (titleHeight * opts.pix + margin) / 2;
    }
    context.beginPath();
    context.setFontSize(subtitlefontSize * opts.pix);
    context.setFillStyle(subtitleFontColor);
    context.fillText(subtitle, startX, startY);
    context.closePath();
    context.stroke();
  }
  if (title) {
    var _textWidth = measureText(title, titlefontSize * opts.pix, context);
    var _startX = center.x - _textWidth / 2 + (opts.title.offsetX || 0);
    var _startY = center.y + titlefontSize * opts.pix / 2 + (opts.title.offsetY || 0) * opts.pix;
    if (subtitle) {
      _startY -= (subtitleHeight * opts.pix + margin) / 2;
    }
    context.beginPath();
    context.setFontSize(titlefontSize * opts.pix);
    context.setFillStyle(titleFontColor);
    context.fillText(title, _startX, _startY);
    context.closePath();
    context.stroke();
  }
}
function drawPointText(points, series, config2, context, opts) {
  var data = series.data;
  var textOffset = series.textOffset ? series.textOffset : 0;
  points.forEach(function(item, index) {
    if (item !== null) {
      context.beginPath();
      var fontSize = series.textSize ? series.textSize * opts.pix : config2.fontSize;
      context.setFontSize(fontSize);
      context.setFillStyle(series.textColor || opts.fontColor);
      var value = data[index];
      if (typeof data[index] === "object" && data[index] !== null) {
        if (data[index].constructor.toString().indexOf("Array") > -1) {
          value = data[index][1];
        } else {
          value = data[index].value;
        }
      }
      var formatVal = series.formatter ? series.formatter(value, index, series, opts) : value;
      context.setTextAlign("center");
      context.fillText(String(formatVal), item.x, item.y - 4 + textOffset * opts.pix);
      context.closePath();
      context.stroke();
      context.setTextAlign("left");
    }
  });
}
function drawMountPointText(points, series, config2, context, opts) {
  series.data;
  var textOffset = series.textOffset ? series.textOffset : 0;
  points.forEach(function(item, index) {
    if (item !== null) {
      context.beginPath();
      var fontSize = series[index].textSize ? series[index].textSize * opts.pix : config2.fontSize;
      context.setFontSize(fontSize);
      context.setFillStyle(series[index].textColor || opts.fontColor);
      var value = item.value;
      var formatVal = series[index].formatter ? series[index].formatter(value, index, series, opts) : value;
      context.setTextAlign("center");
      context.fillText(String(formatVal), item.x, item.y - 4 + textOffset * opts.pix);
      context.closePath();
      context.stroke();
      context.setTextAlign("left");
    }
  });
}
function drawBarPointText(points, series, config2, context, opts) {
  var data = series.data;
  series.textOffset ? series.textOffset : 0;
  points.forEach(function(item, index) {
    if (item !== null) {
      context.beginPath();
      var fontSize = series.textSize ? series.textSize * opts.pix : config2.fontSize;
      context.setFontSize(fontSize);
      context.setFillStyle(series.textColor || opts.fontColor);
      var value = data[index];
      if (typeof data[index] === "object" && data[index] !== null) {
        value = data[index].value;
      }
      var formatVal = series.formatter ? series.formatter(value, index, series, opts) : value;
      context.setTextAlign("left");
      context.fillText(String(formatVal), item.x + 4 * opts.pix, item.y + fontSize / 2 - 3);
      context.closePath();
      context.stroke();
    }
  });
}
function drawGaugeLabel(gaugeOption, radius, centerPosition, opts, config2, context) {
  radius -= gaugeOption.width / 2 + gaugeOption.labelOffset * opts.pix;
  radius = radius < 10 ? 10 : radius;
  let totalAngle = gaugeOption.startAngle - gaugeOption.endAngle + 1;
  let splitAngle = totalAngle / gaugeOption.splitLine.splitNumber;
  let totalNumber = gaugeOption.endNumber - gaugeOption.startNumber;
  let splitNumber = totalNumber / gaugeOption.splitLine.splitNumber;
  let nowAngle = gaugeOption.startAngle;
  let nowNumber = gaugeOption.startNumber;
  for (let i2 = 0; i2 < gaugeOption.splitLine.splitNumber + 1; i2++) {
    var pos = {
      x: radius * Math.cos(nowAngle * Math.PI),
      y: radius * Math.sin(nowAngle * Math.PI)
    };
    var labelText = gaugeOption.formatter ? gaugeOption.formatter(nowNumber, i2, opts) : nowNumber;
    pos.x += centerPosition.x - measureText(labelText, config2.fontSize, context) / 2;
    pos.y += centerPosition.y;
    var startX = pos.x;
    var startY = pos.y;
    context.beginPath();
    context.setFontSize(config2.fontSize);
    context.setFillStyle(gaugeOption.labelColor || opts.fontColor);
    context.fillText(labelText, startX, startY + config2.fontSize / 2);
    context.closePath();
    context.stroke();
    nowAngle += splitAngle;
    if (nowAngle >= 2) {
      nowAngle = nowAngle % 2;
    }
    nowNumber += splitNumber;
  }
}
function drawRadarLabel(angleList, radius, centerPosition, opts, config2, context) {
  var radarOption = opts.extra.radar || {};
  angleList.forEach(function(angle, index) {
    if (radarOption.labelPointShow === true && opts.categories[index] !== "") {
      var posPoint = {
        x: radius * Math.cos(angle),
        y: radius * Math.sin(angle)
      };
      var posPointAxis = convertCoordinateOrigin(posPoint.x, posPoint.y, centerPosition);
      context.setFillStyle(radarOption.labelPointColor);
      context.beginPath();
      context.arc(posPointAxis.x, posPointAxis.y, radarOption.labelPointRadius * opts.pix, 0, 2 * Math.PI, false);
      context.closePath();
      context.fill();
    }
    var pos = {
      x: (radius + config2.radarLabelTextMargin * opts.pix) * Math.cos(angle),
      y: (radius + config2.radarLabelTextMargin * opts.pix) * Math.sin(angle)
    };
    var posRelativeCanvas = convertCoordinateOrigin(pos.x, pos.y, centerPosition);
    var startX = posRelativeCanvas.x;
    var startY = posRelativeCanvas.y;
    if (util.approximatelyEqual(pos.x, 0)) {
      startX -= measureText(opts.categories[index] || "", config2.fontSize, context) / 2;
    } else if (pos.x < 0) {
      startX -= measureText(opts.categories[index] || "", config2.fontSize, context);
    }
    context.beginPath();
    context.setFontSize(config2.fontSize);
    context.setFillStyle(radarOption.labelColor || opts.fontColor);
    context.fillText(opts.categories[index] || "", startX, startY + config2.fontSize / 2);
    context.closePath();
    context.stroke();
  });
}
function drawPieText(series, opts, config2, context, radius, center) {
  var lineRadius = config2.pieChartLinePadding;
  var textObjectCollection = [];
  var lastTextObject = null;
  var seriesConvert = series.map(function(item, index) {
    var text = item.formatter ? item.formatter(item, index, series, opts) : util.toFixed(item._proportion_.toFixed(4) * 100) + "%";
    text = item.labelText ? item.labelText : text;
    var arc = 2 * Math.PI - (item._start_ + 2 * Math.PI * item._proportion_ / 2);
    if (item._rose_proportion_) {
      arc = 2 * Math.PI - (item._start_ + 2 * Math.PI * item._rose_proportion_ / 2);
    }
    var color2 = item.color;
    var radius2 = item._radius_;
    return {
      arc,
      text,
      color: color2,
      radius: radius2,
      textColor: item.textColor,
      textSize: item.textSize,
      labelShow: item.labelShow
    };
  });
  for (let i2 = 0; i2 < seriesConvert.length; i2++) {
    let item = seriesConvert[i2];
    let orginX1 = Math.cos(item.arc) * (item.radius + lineRadius);
    let orginY1 = Math.sin(item.arc) * (item.radius + lineRadius);
    let orginX2 = Math.cos(item.arc) * item.radius;
    let orginY2 = Math.sin(item.arc) * item.radius;
    let orginX3 = orginX1 >= 0 ? orginX1 + config2.pieChartTextPadding : orginX1 - config2.pieChartTextPadding;
    let orginY3 = orginY1;
    let textWidth = measureText(item.text, item.textSize * opts.pix || config2.fontSize, context);
    let startY = orginY3;
    if (lastTextObject && util.isSameXCoordinateArea(lastTextObject.start, {
      x: orginX3
    })) {
      if (orginX3 > 0) {
        startY = Math.min(orginY3, lastTextObject.start.y);
      } else if (orginX1 < 0) {
        startY = Math.max(orginY3, lastTextObject.start.y);
      } else {
        if (orginY3 > 0) {
          startY = Math.max(orginY3, lastTextObject.start.y);
        } else {
          startY = Math.min(orginY3, lastTextObject.start.y);
        }
      }
    }
    if (orginX3 < 0) {
      orginX3 -= textWidth;
    }
    let textObject = {
      lineStart: {
        x: orginX2,
        y: orginY2
      },
      lineEnd: {
        x: orginX1,
        y: orginY1
      },
      start: {
        x: orginX3,
        y: startY
      },
      width: textWidth,
      height: config2.fontSize,
      text: item.text,
      color: item.color,
      textColor: item.textColor,
      textSize: item.textSize
    };
    lastTextObject = avoidCollision(textObject, lastTextObject);
    textObjectCollection.push(lastTextObject);
  }
  for (let i2 = 0; i2 < textObjectCollection.length; i2++) {
    if (seriesConvert[i2].labelShow === false) {
      continue;
    }
    let item = textObjectCollection[i2];
    let lineStartPoistion = convertCoordinateOrigin(item.lineStart.x, item.lineStart.y, center);
    let lineEndPoistion = convertCoordinateOrigin(item.lineEnd.x, item.lineEnd.y, center);
    let textPosition = convertCoordinateOrigin(item.start.x, item.start.y, center);
    context.setLineWidth(1 * opts.pix);
    context.setFontSize(item.textSize * opts.pix || config2.fontSize);
    context.beginPath();
    context.setStrokeStyle(item.color);
    context.setFillStyle(item.color);
    context.moveTo(lineStartPoistion.x, lineStartPoistion.y);
    let curveStartX = item.start.x < 0 ? textPosition.x + item.width : textPosition.x;
    let textStartX = item.start.x < 0 ? textPosition.x - 5 : textPosition.x + 5;
    context.quadraticCurveTo(lineEndPoistion.x, lineEndPoistion.y, curveStartX, textPosition.y);
    context.moveTo(lineStartPoistion.x, lineStartPoistion.y);
    context.stroke();
    context.closePath();
    context.beginPath();
    context.moveTo(textPosition.x + item.width, textPosition.y);
    context.arc(curveStartX, textPosition.y, 2 * opts.pix, 0, 2 * Math.PI);
    context.closePath();
    context.fill();
    context.beginPath();
    context.setFontSize(item.textSize * opts.pix || config2.fontSize);
    context.setFillStyle(item.textColor || opts.fontColor);
    context.fillText(item.text, textStartX, textPosition.y + 3);
    context.closePath();
    context.stroke();
    context.closePath();
  }
}
function drawToolTipSplitLine(offsetX, opts, config2, context) {
  var toolTipOption = opts.extra.tooltip || {};
  toolTipOption.gridType = toolTipOption.gridType == void 0 ? "solid" : toolTipOption.gridType;
  toolTipOption.dashLength = toolTipOption.dashLength == void 0 ? 4 : toolTipOption.dashLength;
  var startY = opts.area[0];
  var endY = opts.height - opts.area[2];
  if (toolTipOption.gridType == "dash") {
    context.setLineDash([toolTipOption.dashLength, toolTipOption.dashLength]);
  }
  context.setStrokeStyle(toolTipOption.gridColor || "#cccccc");
  context.setLineWidth(1 * opts.pix);
  context.beginPath();
  context.moveTo(offsetX, startY);
  context.lineTo(offsetX, endY);
  context.stroke();
  context.setLineDash([]);
  if (toolTipOption.xAxisLabel) {
    let labelText = opts.categories[opts.tooltip.index];
    context.setFontSize(config2.fontSize);
    let textWidth = measureText(labelText, config2.fontSize, context);
    let textX = offsetX - 0.5 * textWidth;
    let textY = endY;
    context.beginPath();
    context.setFillStyle(hexToRgb(toolTipOption.labelBgColor || config2.toolTipBackground, toolTipOption.labelBgOpacity || config2.toolTipOpacity));
    context.setStrokeStyle(toolTipOption.labelBgColor || config2.toolTipBackground);
    context.setLineWidth(1 * opts.pix);
    context.rect(textX - config2.toolTipPadding, textY, textWidth + 2 * config2.toolTipPadding, config2.fontSize + 2 * config2.toolTipPadding);
    context.closePath();
    context.stroke();
    context.fill();
    context.beginPath();
    context.setFontSize(config2.fontSize);
    context.setFillStyle(toolTipOption.labelFontColor || opts.fontColor);
    context.fillText(String(labelText), textX, textY + config2.toolTipPadding + config2.fontSize);
    context.closePath();
    context.stroke();
  }
}
function drawMarkLine(opts, config2, context) {
  let markLineOption = assign({}, {
    type: "solid",
    dashLength: 4,
    data: []
  }, opts.extra.markLine);
  let startX = opts.area[3];
  let endX = opts.width - opts.area[1];
  let points = calMarkLineData(markLineOption.data, opts);
  for (let i2 = 0; i2 < points.length; i2++) {
    let item = assign({}, {
      lineColor: "#DE4A42",
      showLabel: false,
      labelFontColor: "#666666",
      labelBgColor: "#DFE8FF",
      labelBgOpacity: 0.8,
      labelAlign: "left",
      labelOffsetX: 0,
      labelOffsetY: 0
    }, points[i2]);
    if (markLineOption.type == "dash") {
      context.setLineDash([markLineOption.dashLength, markLineOption.dashLength]);
    }
    context.setStrokeStyle(item.lineColor);
    context.setLineWidth(1 * opts.pix);
    context.beginPath();
    context.moveTo(startX, item.y);
    context.lineTo(endX, item.y);
    context.stroke();
    context.setLineDash([]);
    if (item.showLabel) {
      let labelText = item.labelText ? item.labelText : item.value;
      context.setFontSize(config2.fontSize);
      let textWidth = measureText(labelText, config2.fontSize, context);
      let bgWidth = textWidth + config2.toolTipPadding * 2;
      let bgStartX = item.labelAlign == "left" ? opts.area[3] - bgWidth : opts.width - opts.area[1];
      bgStartX += item.labelOffsetX;
      let bgStartY = item.y - 0.5 * config2.fontSize - config2.toolTipPadding;
      bgStartY += item.labelOffsetY;
      let textX = bgStartX + config2.toolTipPadding;
      item.y;
      context.setFillStyle(hexToRgb(item.labelBgColor, item.labelBgOpacity));
      context.setStrokeStyle(item.labelBgColor);
      context.setLineWidth(1 * opts.pix);
      context.beginPath();
      context.rect(bgStartX, bgStartY, bgWidth, config2.fontSize + 2 * config2.toolTipPadding);
      context.closePath();
      context.stroke();
      context.fill();
      context.setFontSize(config2.fontSize);
      context.setTextAlign("left");
      context.setFillStyle(item.labelFontColor);
      context.fillText(String(labelText), textX, bgStartY + config2.fontSize + config2.toolTipPadding / 2);
      context.stroke();
      context.setTextAlign("left");
    }
  }
}
function drawToolTipHorizentalLine(opts, config2, context, eachSpacing, xAxisPoints) {
  var toolTipOption = assign({}, {
    gridType: "solid",
    dashLength: 4
  }, opts.extra.tooltip);
  var startX = opts.area[3];
  var endX = opts.width - opts.area[1];
  if (toolTipOption.gridType == "dash") {
    context.setLineDash([toolTipOption.dashLength, toolTipOption.dashLength]);
  }
  context.setStrokeStyle(toolTipOption.gridColor || "#cccccc");
  context.setLineWidth(1 * opts.pix);
  context.beginPath();
  context.moveTo(startX, opts.tooltip.offset.y);
  context.lineTo(endX, opts.tooltip.offset.y);
  context.stroke();
  context.setLineDash([]);
  if (toolTipOption.yAxisLabel) {
    let labelText = calTooltipYAxisData(opts.tooltip.offset.y, opts.series, opts);
    let widthArr = opts.chartData.yAxisData.yAxisWidth;
    let tStartLeft = opts.area[3];
    let tStartRight = opts.width - opts.area[1];
    for (let i2 = 0; i2 < labelText.length; i2++) {
      context.setFontSize(config2.fontSize);
      let textWidth = measureText(labelText[i2], config2.fontSize, context);
      let bgStartX, bgEndX, bgWidth;
      if (widthArr[i2].position == "left") {
        bgStartX = tStartLeft - widthArr[i2].width;
        bgEndX = Math.max(bgStartX, bgStartX + textWidth + config2.toolTipPadding * 2);
      } else {
        bgStartX = tStartRight;
        bgEndX = Math.max(bgStartX + widthArr[i2].width, bgStartX + textWidth + config2.toolTipPadding * 2);
      }
      bgWidth = bgEndX - bgStartX;
      let textX = bgStartX + (bgWidth - textWidth) / 2;
      let textY = opts.tooltip.offset.y;
      context.beginPath();
      context.setFillStyle(hexToRgb(toolTipOption.labelBgColor || config2.toolTipBackground, toolTipOption.labelBgOpacity || config2.toolTipOpacity));
      context.setStrokeStyle(toolTipOption.labelBgColor || config2.toolTipBackground);
      context.setLineWidth(1 * opts.pix);
      context.rect(bgStartX, textY - 0.5 * config2.fontSize - config2.toolTipPadding, bgWidth, config2.fontSize + 2 * config2.toolTipPadding);
      context.closePath();
      context.stroke();
      context.fill();
      context.beginPath();
      context.setFontSize(config2.fontSize);
      context.setFillStyle(toolTipOption.labelFontColor || opts.fontColor);
      context.fillText(labelText[i2], textX, textY + 0.5 * config2.fontSize);
      context.closePath();
      context.stroke();
      if (widthArr[i2].position == "left") {
        tStartLeft -= widthArr[i2].width + opts.yAxis.padding * opts.pix;
      } else {
        tStartRight += widthArr[i2].width + opts.yAxis.padding * opts.pix;
      }
    }
  }
}
function drawToolTipSplitArea(offsetX, opts, config2, context, eachSpacing) {
  var toolTipOption = assign({}, {
    activeBgColor: "#000000",
    activeBgOpacity: 0.08,
    activeWidth: eachSpacing
  }, opts.extra.column);
  toolTipOption.activeWidth = toolTipOption.activeWidth > eachSpacing ? eachSpacing : toolTipOption.activeWidth;
  var startY = opts.area[0];
  var endY = opts.height - opts.area[2];
  context.beginPath();
  context.setFillStyle(hexToRgb(toolTipOption.activeBgColor, toolTipOption.activeBgOpacity));
  context.rect(offsetX - toolTipOption.activeWidth / 2, startY, toolTipOption.activeWidth, endY - startY);
  context.closePath();
  context.fill();
  context.setFillStyle("#FFFFFF");
}
function drawBarToolTipSplitArea(offsetX, opts, config2, context, eachSpacing) {
  var toolTipOption = assign({}, {
    activeBgColor: "#000000",
    activeBgOpacity: 0.08
  }, opts.extra.bar);
  var startX = opts.area[3];
  var endX = opts.width - opts.area[1];
  context.beginPath();
  context.setFillStyle(hexToRgb(toolTipOption.activeBgColor, toolTipOption.activeBgOpacity));
  context.rect(startX, offsetX - eachSpacing / 2, endX - startX, eachSpacing);
  context.closePath();
  context.fill();
  context.setFillStyle("#FFFFFF");
}
function drawToolTip(textList, offset, opts, config2, context, eachSpacing, xAxisPoints) {
  var toolTipOption = assign({}, {
    showBox: true,
    showArrow: true,
    showCategory: false,
    bgColor: "#000000",
    bgOpacity: 0.7,
    borderColor: "#000000",
    borderWidth: 0,
    borderRadius: 0,
    borderOpacity: 0.7,
    fontColor: "#FFFFFF",
    splitLine: true
  }, opts.extra.tooltip);
  if (toolTipOption.showCategory == true && opts.categories) {
    textList.unshift({ text: opts.categories[opts.tooltip.index], color: null });
  }
  var legendWidth = 4 * opts.pix;
  var legendMarginRight = 5 * opts.pix;
  var arrowWidth = toolTipOption.showArrow ? 8 * opts.pix : 0;
  var isOverRightBorder = false;
  if (opts.type == "line" || opts.type == "mount" || opts.type == "area" || opts.type == "candle" || opts.type == "mix") {
    if (toolTipOption.splitLine == true) {
      drawToolTipSplitLine(opts.tooltip.offset.x, opts, config2, context);
    }
  }
  offset = assign({
    x: 0,
    y: 0
  }, offset);
  offset.y -= 8 * opts.pix;
  var textWidth = textList.map(function(item) {
    return measureText(item.text, config2.fontSize, context);
  });
  var toolTipWidth = legendWidth + legendMarginRight + 4 * config2.toolTipPadding + Math.max.apply(null, textWidth);
  var toolTipHeight = 2 * config2.toolTipPadding + textList.length * config2.toolTipLineHeight;
  if (toolTipOption.showBox == false) {
    return;
  }
  if (offset.x - Math.abs(opts._scrollDistance_ || 0) + arrowWidth + toolTipWidth > opts.width) {
    isOverRightBorder = true;
  }
  if (toolTipHeight + offset.y > opts.height) {
    offset.y = opts.height - toolTipHeight;
  }
  context.beginPath();
  context.setFillStyle(hexToRgb(toolTipOption.bgColor || config2.toolTipBackground, toolTipOption.bgOpacity || config2.toolTipOpacity));
  context.setLineWidth(toolTipOption.borderWidth * opts.pix);
  context.setStrokeStyle(hexToRgb(toolTipOption.borderColor, toolTipOption.borderOpacity));
  var radius = toolTipOption.borderRadius;
  if (isOverRightBorder) {
    if (toolTipOption.showArrow) {
      context.moveTo(offset.x, offset.y + 10 * opts.pix);
      context.lineTo(offset.x - arrowWidth, offset.y + 10 * opts.pix + 5 * opts.pix);
    }
    context.arc(offset.x - arrowWidth - radius, offset.y + toolTipHeight - radius, radius, 0, Math.PI / 2, false);
    context.arc(
      offset.x - arrowWidth - Math.round(toolTipWidth) + radius,
      offset.y + toolTipHeight - radius,
      radius,
      Math.PI / 2,
      Math.PI,
      false
    );
    context.arc(offset.x - arrowWidth - Math.round(toolTipWidth) + radius, offset.y + radius, radius, -Math.PI, -Math.PI / 2, false);
    context.arc(offset.x - arrowWidth - radius, offset.y + radius, radius, -Math.PI / 2, 0, false);
    if (toolTipOption.showArrow) {
      context.lineTo(offset.x - arrowWidth, offset.y + 10 * opts.pix - 5 * opts.pix);
      context.lineTo(offset.x, offset.y + 10 * opts.pix);
    }
  } else {
    if (toolTipOption.showArrow) {
      context.moveTo(offset.x, offset.y + 10 * opts.pix);
      context.lineTo(offset.x + arrowWidth, offset.y + 10 * opts.pix - 5 * opts.pix);
    }
    context.arc(offset.x + arrowWidth + radius, offset.y + radius, radius, -Math.PI, -Math.PI / 2, false);
    context.arc(
      offset.x + arrowWidth + Math.round(toolTipWidth) - radius,
      offset.y + radius,
      radius,
      -Math.PI / 2,
      0,
      false
    );
    context.arc(
      offset.x + arrowWidth + Math.round(toolTipWidth) - radius,
      offset.y + toolTipHeight - radius,
      radius,
      0,
      Math.PI / 2,
      false
    );
    context.arc(offset.x + arrowWidth + radius, offset.y + toolTipHeight - radius, radius, Math.PI / 2, Math.PI, false);
    if (toolTipOption.showArrow) {
      context.lineTo(offset.x + arrowWidth, offset.y + 10 * opts.pix + 5 * opts.pix);
      context.lineTo(offset.x, offset.y + 10 * opts.pix);
    }
  }
  context.closePath();
  context.fill();
  if (toolTipOption.borderWidth > 0) {
    context.stroke();
  }
  textList.forEach(function(item, index) {
    if (item.color !== null) {
      context.beginPath();
      context.setFillStyle(item.color);
      var startX = offset.x + arrowWidth + 2 * config2.toolTipPadding;
      var startY = offset.y + (config2.toolTipLineHeight - config2.fontSize) / 2 + config2.toolTipLineHeight * index + config2.toolTipPadding + 1;
      if (isOverRightBorder) {
        startX = offset.x - toolTipWidth - arrowWidth + 2 * config2.toolTipPadding;
      }
      context.fillRect(startX, startY, legendWidth, config2.fontSize);
      context.closePath();
    }
  });
  textList.forEach(function(item, index) {
    var startX = offset.x + arrowWidth + 2 * config2.toolTipPadding + legendWidth + legendMarginRight;
    if (isOverRightBorder) {
      startX = offset.x - toolTipWidth - arrowWidth + 2 * config2.toolTipPadding + +legendWidth + legendMarginRight;
    }
    var startY = offset.y + (config2.toolTipLineHeight - config2.fontSize) / 2 + config2.toolTipLineHeight * index + config2.toolTipPadding;
    context.beginPath();
    context.setFontSize(config2.fontSize);
    context.setFillStyle(toolTipOption.fontColor);
    context.fillText(item.text, startX, startY + config2.fontSize);
    context.closePath();
    context.stroke();
  });
}
function drawColumnDataPoints(series, opts, config2, context) {
  let process = arguments.length > 4 && arguments[4] !== void 0 ? arguments[4] : 1;
  let xAxisData = opts.chartData.xAxisData, xAxisPoints = xAxisData.xAxisPoints, eachSpacing = xAxisData.eachSpacing;
  let columnOption = assign({}, {
    type: "group",
    width: eachSpacing / 2,
    meterBorder: 4,
    meterFillColor: "#FFFFFF",
    barBorderCircle: false,
    barBorderRadius: [],
    seriesGap: 2,
    linearType: "none",
    linearOpacity: 1,
    customColor: [],
    colorStop: 0
  }, opts.extra.column);
  let calPoints = [];
  context.save();
  let leftNum = -2;
  let rightNum = xAxisPoints.length + 2;
  if (opts._scrollDistance_ && opts._scrollDistance_ !== 0 && opts.enableScroll === true) {
    context.translate(opts._scrollDistance_, 0);
    leftNum = Math.floor(-opts._scrollDistance_ / eachSpacing) - 2;
    rightNum = leftNum + opts.xAxis.itemCount + 4;
  }
  if (opts.tooltip && opts.tooltip.textList && opts.tooltip.textList.length && process === 1) {
    drawToolTipSplitArea(opts.tooltip.offset.x, opts, config2, context, eachSpacing);
  }
  columnOption.customColor = fillCustomColor(columnOption.linearType, columnOption.customColor, series, config2);
  series.forEach(function(eachSeries, seriesIndex) {
    let ranges, minRange, maxRange;
    ranges = [].concat(opts.chartData.yAxisData.ranges[eachSeries.index]);
    minRange = ranges.pop();
    maxRange = ranges.shift();
    var data = eachSeries.data;
    switch (columnOption.type) {
      case "group":
        var points = getDataPoints(data, minRange, maxRange, xAxisPoints, eachSpacing, opts, config2, process);
        var tooltipPoints = getStackDataPoints(data, minRange, maxRange, xAxisPoints, eachSpacing, opts, config2, seriesIndex, series, process);
        calPoints.push(tooltipPoints);
        points = fixColumeData(points, eachSpacing, series.length, seriesIndex, config2, opts);
        for (let i2 = 0; i2 < points.length; i2++) {
          let item = points[i2];
          if (item !== null && i2 > leftNum && i2 < rightNum) {
            var startX = item.x - item.width / 2;
            var height = opts.height - item.y - opts.area[2];
            context.beginPath();
            var fillColor = item.color || eachSeries.color;
            var strokeColor = item.color || eachSeries.color;
            if (columnOption.linearType !== "none") {
              var grd = context.createLinearGradient(startX, item.y, startX, opts.height - opts.area[2]);
              if (columnOption.linearType == "opacity") {
                grd.addColorStop(0, hexToRgb(fillColor, columnOption.linearOpacity));
                grd.addColorStop(1, hexToRgb(fillColor, 1));
              } else {
                grd.addColorStop(0, hexToRgb(columnOption.customColor[eachSeries.linearIndex], columnOption.linearOpacity));
                grd.addColorStop(columnOption.colorStop, hexToRgb(columnOption.customColor[eachSeries.linearIndex], columnOption.linearOpacity));
                grd.addColorStop(1, hexToRgb(fillColor, 1));
              }
              fillColor = grd;
            }
            if (columnOption.barBorderRadius && columnOption.barBorderRadius.length === 4 || columnOption.barBorderCircle === true) {
              const left = startX;
              const top = item.y;
              const width = item.width;
              const height2 = opts.height - opts.area[2] - item.y;
              if (columnOption.barBorderCircle) {
                columnOption.barBorderRadius = [width / 2, width / 2, 0, 0];
              }
              let [r0, r1, r2, r3] = columnOption.barBorderRadius;
              let minRadius = Math.min(width / 2, height2 / 2);
              r0 = r0 > minRadius ? minRadius : r0;
              r1 = r1 > minRadius ? minRadius : r1;
              r2 = r2 > minRadius ? minRadius : r2;
              r3 = r3 > minRadius ? minRadius : r3;
              r0 = r0 < 0 ? 0 : r0;
              r1 = r1 < 0 ? 0 : r1;
              r2 = r2 < 0 ? 0 : r2;
              r3 = r3 < 0 ? 0 : r3;
              context.arc(left + r0, top + r0, r0, -Math.PI, -Math.PI / 2);
              context.arc(left + width - r1, top + r1, r1, -Math.PI / 2, 0);
              context.arc(left + width - r2, top + height2 - r2, r2, 0, Math.PI / 2);
              context.arc(left + r3, top + height2 - r3, r3, Math.PI / 2, Math.PI);
            } else {
              context.moveTo(startX, item.y);
              context.lineTo(startX + item.width, item.y);
              context.lineTo(startX + item.width, opts.height - opts.area[2]);
              context.lineTo(startX, opts.height - opts.area[2]);
              context.lineTo(startX, item.y);
              context.setLineWidth(1);
              context.setStrokeStyle(strokeColor);
            }
            context.setFillStyle(fillColor);
            context.closePath();
            context.fill();
          }
        }
        break;
      case "stack":
        var points = getStackDataPoints(data, minRange, maxRange, xAxisPoints, eachSpacing, opts, config2, seriesIndex, series, process);
        calPoints.push(points);
        points = fixColumeStackData(points, eachSpacing, series.length, seriesIndex, config2, opts);
        for (let i2 = 0; i2 < points.length; i2++) {
          let item = points[i2];
          if (item !== null && i2 > leftNum && i2 < rightNum) {
            context.beginPath();
            var fillColor = item.color || eachSeries.color;
            var startX = item.x - item.width / 2 + 1;
            var height = opts.height - item.y - opts.area[2];
            var height0 = opts.height - item.y0 - opts.area[2];
            if (seriesIndex > 0) {
              height -= height0;
            }
            context.setFillStyle(fillColor);
            context.moveTo(startX, item.y);
            context.fillRect(startX, item.y, item.width, height);
            context.closePath();
            context.fill();
          }
        }
        break;
      case "meter":
        var points = getDataPoints(data, minRange, maxRange, xAxisPoints, eachSpacing, opts, config2, process);
        calPoints.push(points);
        points = fixColumeMeterData(points, eachSpacing, series.length, seriesIndex, config2, opts, columnOption.meterBorder);
        for (let i2 = 0; i2 < points.length; i2++) {
          let item = points[i2];
          if (item !== null && i2 > leftNum && i2 < rightNum) {
            context.beginPath();
            if (seriesIndex == 0 && columnOption.meterBorder > 0) {
              context.setStrokeStyle(eachSeries.color);
              context.setLineWidth(columnOption.meterBorder * opts.pix);
            }
            if (seriesIndex == 0) {
              context.setFillStyle(columnOption.meterFillColor);
            } else {
              context.setFillStyle(item.color || eachSeries.color);
            }
            var startX = item.x - item.width / 2;
            var height = opts.height - item.y - opts.area[2];
            if (columnOption.barBorderRadius && columnOption.barBorderRadius.length === 4 || columnOption.barBorderCircle === true) {
              const left = startX;
              const top = item.y;
              const width = item.width;
              const height2 = opts.height - opts.area[2] - item.y;
              if (columnOption.barBorderCircle) {
                columnOption.barBorderRadius = [width / 2, width / 2, 0, 0];
              }
              let [r0, r1, r2, r3] = columnOption.barBorderRadius;
              let minRadius = Math.min(width / 2, height2 / 2);
              r0 = r0 > minRadius ? minRadius : r0;
              r1 = r1 > minRadius ? minRadius : r1;
              r2 = r2 > minRadius ? minRadius : r2;
              r3 = r3 > minRadius ? minRadius : r3;
              r0 = r0 < 0 ? 0 : r0;
              r1 = r1 < 0 ? 0 : r1;
              r2 = r2 < 0 ? 0 : r2;
              r3 = r3 < 0 ? 0 : r3;
              context.arc(left + r0, top + r0, r0, -Math.PI, -Math.PI / 2);
              context.arc(left + width - r1, top + r1, r1, -Math.PI / 2, 0);
              context.arc(left + width - r2, top + height2 - r2, r2, 0, Math.PI / 2);
              context.arc(left + r3, top + height2 - r3, r3, Math.PI / 2, Math.PI);
              context.fill();
            } else {
              context.moveTo(startX, item.y);
              context.lineTo(startX + item.width, item.y);
              context.lineTo(startX + item.width, opts.height - opts.area[2]);
              context.lineTo(startX, opts.height - opts.area[2]);
              context.lineTo(startX, item.y);
              context.fill();
            }
            if (seriesIndex == 0 && columnOption.meterBorder > 0) {
              context.closePath();
              context.stroke();
            }
          }
        }
        break;
    }
  });
  if (opts.dataLabel !== false && process === 1) {
    series.forEach(function(eachSeries, seriesIndex) {
      let ranges, minRange, maxRange;
      ranges = [].concat(opts.chartData.yAxisData.ranges[eachSeries.index]);
      minRange = ranges.pop();
      maxRange = ranges.shift();
      var data = eachSeries.data;
      switch (columnOption.type) {
        case "group":
          var points = getDataPoints(data, minRange, maxRange, xAxisPoints, eachSpacing, opts, config2, process);
          points = fixColumeData(points, eachSpacing, series.length, seriesIndex, config2, opts);
          drawPointText(points, eachSeries, config2, context, opts);
          break;
        case "stack":
          var points = getStackDataPoints(data, minRange, maxRange, xAxisPoints, eachSpacing, opts, config2, seriesIndex, series, process);
          drawPointText(points, eachSeries, config2, context, opts);
          break;
        case "meter":
          var points = getDataPoints(data, minRange, maxRange, xAxisPoints, eachSpacing, opts, config2, process);
          drawPointText(points, eachSeries, config2, context, opts);
          break;
      }
    });
  }
  context.restore();
  return {
    xAxisPoints,
    calPoints,
    eachSpacing
  };
}
function drawMountDataPoints(series, opts, config2, context) {
  let process = arguments.length > 4 && arguments[4] !== void 0 ? arguments[4] : 1;
  let xAxisData = opts.chartData.xAxisData, xAxisPoints = xAxisData.xAxisPoints, eachSpacing = xAxisData.eachSpacing;
  let mountOption = assign({}, {
    type: "mount",
    widthRatio: 1,
    borderWidth: 1,
    barBorderCircle: false,
    barBorderRadius: [],
    linearType: "none",
    linearOpacity: 1,
    customColor: [],
    colorStop: 0
  }, opts.extra.mount);
  mountOption.widthRatio = mountOption.widthRatio <= 0 ? 0 : mountOption.widthRatio;
  mountOption.widthRatio = mountOption.widthRatio >= 2 ? 2 : mountOption.widthRatio;
  context.save();
  let leftNum = -2;
  let rightNum = xAxisPoints.length + 2;
  if (opts._scrollDistance_ && opts._scrollDistance_ !== 0 && opts.enableScroll === true) {
    context.translate(opts._scrollDistance_, 0);
    leftNum = Math.floor(-opts._scrollDistance_ / eachSpacing) - 2;
    rightNum = leftNum + opts.xAxis.itemCount + 4;
  }
  mountOption.customColor = fillCustomColor(mountOption.linearType, mountOption.customColor, series, config2);
  let ranges, minRange, maxRange;
  ranges = [].concat(opts.chartData.yAxisData.ranges[0]);
  minRange = ranges.pop();
  maxRange = ranges.shift();
  var points = getMountDataPoints(series, minRange, maxRange, xAxisPoints, eachSpacing, opts, mountOption, process);
  switch (mountOption.type) {
    case "bar":
      for (let i2 = 0; i2 < points.length; i2++) {
        let item = points[i2];
        if (item !== null && i2 > leftNum && i2 < rightNum) {
          var startX = item.x - eachSpacing * mountOption.widthRatio / 2;
          var height = opts.height - item.y - opts.area[2];
          context.beginPath();
          var fillColor = item.color || series[i2].color;
          var strokeColor = item.color || series[i2].color;
          if (mountOption.linearType !== "none") {
            var grd = context.createLinearGradient(startX, item.y, startX, opts.height - opts.area[2]);
            if (mountOption.linearType == "opacity") {
              grd.addColorStop(0, hexToRgb(fillColor, mountOption.linearOpacity));
              grd.addColorStop(1, hexToRgb(fillColor, 1));
            } else {
              grd.addColorStop(0, hexToRgb(mountOption.customColor[series[i2].linearIndex], mountOption.linearOpacity));
              grd.addColorStop(mountOption.colorStop, hexToRgb(mountOption.customColor[series[i2].linearIndex], mountOption.linearOpacity));
              grd.addColorStop(1, hexToRgb(fillColor, 1));
            }
            fillColor = grd;
          }
          if (mountOption.barBorderRadius && mountOption.barBorderRadius.length === 4 || mountOption.barBorderCircle === true) {
            const left = startX;
            const top = item.y;
            const width = item.width;
            const height2 = opts.height - opts.area[2] - item.y - mountOption.borderWidth * opts.pix / 2;
            if (mountOption.barBorderCircle) {
              mountOption.barBorderRadius = [width / 2, width / 2, 0, 0];
            }
            let [r0, r1, r2, r3] = mountOption.barBorderRadius;
            let minRadius = Math.min(width / 2, height2 / 2);
            r0 = r0 > minRadius ? minRadius : r0;
            r1 = r1 > minRadius ? minRadius : r1;
            r2 = r2 > minRadius ? minRadius : r2;
            r3 = r3 > minRadius ? minRadius : r3;
            r0 = r0 < 0 ? 0 : r0;
            r1 = r1 < 0 ? 0 : r1;
            r2 = r2 < 0 ? 0 : r2;
            r3 = r3 < 0 ? 0 : r3;
            context.arc(left + r0, top + r0, r0, -Math.PI, -Math.PI / 2);
            context.arc(left + width - r1, top + r1, r1, -Math.PI / 2, 0);
            context.arc(left + width - r2, top + height2 - r2, r2, 0, Math.PI / 2);
            context.arc(left + r3, top + height2 - r3, r3, Math.PI / 2, Math.PI);
          } else {
            context.moveTo(startX, item.y);
            context.lineTo(startX + item.width, item.y);
            context.lineTo(startX + item.width, opts.height - opts.area[2]);
            context.lineTo(startX, opts.height - opts.area[2]);
            context.lineTo(startX, item.y);
          }
          context.setStrokeStyle(strokeColor);
          context.setFillStyle(fillColor);
          if (mountOption.borderWidth > 0) {
            context.setLineWidth(mountOption.borderWidth * opts.pix);
            context.closePath();
            context.stroke();
          }
          context.fill();
        }
      }
      break;
    case "triangle":
      for (let i2 = 0; i2 < points.length; i2++) {
        let item = points[i2];
        if (item !== null && i2 > leftNum && i2 < rightNum) {
          var startX = item.x - eachSpacing * mountOption.widthRatio / 2;
          var height = opts.height - item.y - opts.area[2];
          context.beginPath();
          var fillColor = item.color || series[i2].color;
          var strokeColor = item.color || series[i2].color;
          if (mountOption.linearType !== "none") {
            var grd = context.createLinearGradient(startX, item.y, startX, opts.height - opts.area[2]);
            if (mountOption.linearType == "opacity") {
              grd.addColorStop(0, hexToRgb(fillColor, mountOption.linearOpacity));
              grd.addColorStop(1, hexToRgb(fillColor, 1));
            } else {
              grd.addColorStop(0, hexToRgb(mountOption.customColor[series[i2].linearIndex], mountOption.linearOpacity));
              grd.addColorStop(mountOption.colorStop, hexToRgb(mountOption.customColor[series[i2].linearIndex], mountOption.linearOpacity));
              grd.addColorStop(1, hexToRgb(fillColor, 1));
            }
            fillColor = grd;
          }
          context.moveTo(startX, opts.height - opts.area[2]);
          context.lineTo(item.x, item.y);
          context.lineTo(startX + item.width, opts.height - opts.area[2]);
          context.setStrokeStyle(strokeColor);
          context.setFillStyle(fillColor);
          if (mountOption.borderWidth > 0) {
            context.setLineWidth(mountOption.borderWidth * opts.pix);
            context.stroke();
          }
          context.fill();
        }
      }
      break;
    case "mount":
      for (let i2 = 0; i2 < points.length; i2++) {
        let item = points[i2];
        if (item !== null && i2 > leftNum && i2 < rightNum) {
          var startX = item.x - eachSpacing * mountOption.widthRatio / 2;
          var height = opts.height - item.y - opts.area[2];
          context.beginPath();
          var fillColor = item.color || series[i2].color;
          var strokeColor = item.color || series[i2].color;
          if (mountOption.linearType !== "none") {
            var grd = context.createLinearGradient(startX, item.y, startX, opts.height - opts.area[2]);
            if (mountOption.linearType == "opacity") {
              grd.addColorStop(0, hexToRgb(fillColor, mountOption.linearOpacity));
              grd.addColorStop(1, hexToRgb(fillColor, 1));
            } else {
              grd.addColorStop(0, hexToRgb(mountOption.customColor[series[i2].linearIndex], mountOption.linearOpacity));
              grd.addColorStop(mountOption.colorStop, hexToRgb(mountOption.customColor[series[i2].linearIndex], mountOption.linearOpacity));
              grd.addColorStop(1, hexToRgb(fillColor, 1));
            }
            fillColor = grd;
          }
          context.moveTo(startX, opts.height - opts.area[2]);
          context.bezierCurveTo(item.x - item.width / 4, opts.height - opts.area[2], item.x - item.width / 4, item.y, item.x, item.y);
          context.bezierCurveTo(item.x + item.width / 4, item.y, item.x + item.width / 4, opts.height - opts.area[2], startX + item.width, opts.height - opts.area[2]);
          context.setStrokeStyle(strokeColor);
          context.setFillStyle(fillColor);
          if (mountOption.borderWidth > 0) {
            context.setLineWidth(mountOption.borderWidth * opts.pix);
            context.stroke();
          }
          context.fill();
        }
      }
      break;
    case "sharp":
      for (let i2 = 0; i2 < points.length; i2++) {
        let item = points[i2];
        if (item !== null && i2 > leftNum && i2 < rightNum) {
          var startX = item.x - eachSpacing * mountOption.widthRatio / 2;
          var height = opts.height - item.y - opts.area[2];
          context.beginPath();
          var fillColor = item.color || series[i2].color;
          var strokeColor = item.color || series[i2].color;
          if (mountOption.linearType !== "none") {
            var grd = context.createLinearGradient(startX, item.y, startX, opts.height - opts.area[2]);
            if (mountOption.linearType == "opacity") {
              grd.addColorStop(0, hexToRgb(fillColor, mountOption.linearOpacity));
              grd.addColorStop(1, hexToRgb(fillColor, 1));
            } else {
              grd.addColorStop(0, hexToRgb(mountOption.customColor[series[i2].linearIndex], mountOption.linearOpacity));
              grd.addColorStop(mountOption.colorStop, hexToRgb(mountOption.customColor[series[i2].linearIndex], mountOption.linearOpacity));
              grd.addColorStop(1, hexToRgb(fillColor, 1));
            }
            fillColor = grd;
          }
          context.moveTo(startX, opts.height - opts.area[2]);
          context.quadraticCurveTo(item.x - 0, opts.height - opts.area[2] - height / 4, item.x, item.y);
          context.quadraticCurveTo(item.x + 0, opts.height - opts.area[2] - height / 4, startX + item.width, opts.height - opts.area[2]);
          context.setStrokeStyle(strokeColor);
          context.setFillStyle(fillColor);
          if (mountOption.borderWidth > 0) {
            context.setLineWidth(mountOption.borderWidth * opts.pix);
            context.stroke();
          }
          context.fill();
        }
      }
      break;
  }
  if (opts.dataLabel !== false && process === 1) {
    let ranges2, minRange2, maxRange2;
    ranges2 = [].concat(opts.chartData.yAxisData.ranges[0]);
    minRange2 = ranges2.pop();
    maxRange2 = ranges2.shift();
    var points = getMountDataPoints(series, minRange2, maxRange2, xAxisPoints, eachSpacing, opts, mountOption, process);
    drawMountPointText(points, series, config2, context, opts);
  }
  context.restore();
  return {
    xAxisPoints,
    calPoints: points,
    eachSpacing
  };
}
function drawBarDataPoints(series, opts, config2, context) {
  let process = arguments.length > 4 && arguments[4] !== void 0 ? arguments[4] : 1;
  let yAxisPoints = [];
  let eachSpacing = (opts.height - opts.area[0] - opts.area[2]) / opts.categories.length;
  for (let i2 = 0; i2 < opts.categories.length; i2++) {
    yAxisPoints.push(opts.area[0] + eachSpacing / 2 + eachSpacing * i2);
  }
  let columnOption = assign({}, {
    type: "group",
    width: eachSpacing / 2,
    meterBorder: 4,
    meterFillColor: "#FFFFFF",
    barBorderCircle: false,
    barBorderRadius: [],
    seriesGap: 2,
    linearType: "none",
    linearOpacity: 1,
    customColor: [],
    colorStop: 0
  }, opts.extra.bar);
  let calPoints = [];
  context.save();
  let leftNum = -2;
  let rightNum = yAxisPoints.length + 2;
  if (opts.tooltip && opts.tooltip.textList && opts.tooltip.textList.length && process === 1) {
    drawBarToolTipSplitArea(opts.tooltip.offset.y, opts, config2, context, eachSpacing);
  }
  columnOption.customColor = fillCustomColor(columnOption.linearType, columnOption.customColor, series, config2);
  series.forEach(function(eachSeries, seriesIndex) {
    let ranges, minRange, maxRange;
    ranges = [].concat(opts.chartData.xAxisData.ranges);
    maxRange = ranges.pop();
    minRange = ranges.shift();
    var data = eachSeries.data;
    switch (columnOption.type) {
      case "group":
        var points = getBarDataPoints(data, minRange, maxRange, yAxisPoints, eachSpacing, opts, config2, process);
        var tooltipPoints = getBarStackDataPoints(data, minRange, maxRange, yAxisPoints, eachSpacing, opts, config2, seriesIndex, series, process);
        calPoints.push(tooltipPoints);
        points = fixBarData(points, eachSpacing, series.length, seriesIndex, config2, opts);
        for (let i2 = 0; i2 < points.length; i2++) {
          let item = points[i2];
          if (item !== null && i2 > leftNum && i2 < rightNum) {
            var startX = opts.area[3];
            var startY = item.y - item.width / 2;
            item.height;
            context.beginPath();
            var fillColor = item.color || eachSeries.color;
            var strokeColor = item.color || eachSeries.color;
            if (columnOption.linearType !== "none") {
              var grd = context.createLinearGradient(startX, item.y, item.x, item.y);
              if (columnOption.linearType == "opacity") {
                grd.addColorStop(0, hexToRgb(fillColor, columnOption.linearOpacity));
                grd.addColorStop(1, hexToRgb(fillColor, 1));
              } else {
                grd.addColorStop(0, hexToRgb(columnOption.customColor[eachSeries.linearIndex], columnOption.linearOpacity));
                grd.addColorStop(columnOption.colorStop, hexToRgb(columnOption.customColor[eachSeries.linearIndex], columnOption.linearOpacity));
                grd.addColorStop(1, hexToRgb(fillColor, 1));
              }
              fillColor = grd;
            }
            if (columnOption.barBorderRadius && columnOption.barBorderRadius.length === 4 || columnOption.barBorderCircle === true) {
              const left = startX;
              const width = item.width;
              const top = item.y - item.width / 2;
              const height = item.height;
              if (columnOption.barBorderCircle) {
                columnOption.barBorderRadius = [width / 2, width / 2, 0, 0];
              }
              let [r0, r1, r2, r3] = columnOption.barBorderRadius;
              let minRadius = Math.min(width / 2, height / 2);
              r0 = r0 > minRadius ? minRadius : r0;
              r1 = r1 > minRadius ? minRadius : r1;
              r2 = r2 > minRadius ? minRadius : r2;
              r3 = r3 > minRadius ? minRadius : r3;
              r0 = r0 < 0 ? 0 : r0;
              r1 = r1 < 0 ? 0 : r1;
              r2 = r2 < 0 ? 0 : r2;
              r3 = r3 < 0 ? 0 : r3;
              context.arc(left + r3, top + r3, r3, -Math.PI, -Math.PI / 2);
              context.arc(item.x - r0, top + r0, r0, -Math.PI / 2, 0);
              context.arc(item.x - r1, top + width - r1, r1, 0, Math.PI / 2);
              context.arc(left + r2, top + width - r2, r2, Math.PI / 2, Math.PI);
            } else {
              context.moveTo(startX, startY);
              context.lineTo(item.x, startY);
              context.lineTo(item.x, startY + item.width);
              context.lineTo(startX, startY + item.width);
              context.lineTo(startX, startY);
              context.setLineWidth(1);
              context.setStrokeStyle(strokeColor);
            }
            context.setFillStyle(fillColor);
            context.closePath();
            context.fill();
          }
        }
        break;
      case "stack":
        var points = getBarStackDataPoints(data, minRange, maxRange, yAxisPoints, eachSpacing, opts, config2, seriesIndex, series, process);
        calPoints.push(points);
        points = fixBarStackData(points, eachSpacing, series.length, seriesIndex, config2, opts);
        for (let i2 = 0; i2 < points.length; i2++) {
          let item = points[i2];
          if (item !== null && i2 > leftNum && i2 < rightNum) {
            context.beginPath();
            var fillColor = item.color || eachSeries.color;
            var startX = item.x0;
            context.setFillStyle(fillColor);
            context.moveTo(startX, item.y - item.width / 2);
            context.fillRect(startX, item.y - item.width / 2, item.height, item.width);
            context.closePath();
            context.fill();
          }
        }
        break;
    }
  });
  if (opts.dataLabel !== false && process === 1) {
    series.forEach(function(eachSeries, seriesIndex) {
      let ranges, minRange, maxRange;
      ranges = [].concat(opts.chartData.xAxisData.ranges);
      maxRange = ranges.pop();
      minRange = ranges.shift();
      var data = eachSeries.data;
      switch (columnOption.type) {
        case "group":
          var points = getBarDataPoints(data, minRange, maxRange, yAxisPoints, eachSpacing, opts, config2, process);
          points = fixBarData(points, eachSpacing, series.length, seriesIndex, config2, opts);
          drawBarPointText(points, eachSeries, config2, context, opts);
          break;
        case "stack":
          var points = getBarStackDataPoints(data, minRange, maxRange, yAxisPoints, eachSpacing, opts, config2, seriesIndex, series, process);
          drawBarPointText(points, eachSeries, config2, context, opts);
          break;
      }
    });
  }
  return {
    yAxisPoints,
    calPoints,
    eachSpacing
  };
}
function drawCandleDataPoints(series, seriesMA, opts, config2, context) {
  var process = arguments.length > 5 && arguments[5] !== void 0 ? arguments[5] : 1;
  var candleOption = assign({}, {
    color: {},
    average: {}
  }, opts.extra.candle);
  candleOption.color = assign({}, {
    upLine: "#f04864",
    upFill: "#f04864",
    downLine: "#2fc25b",
    downFill: "#2fc25b"
  }, candleOption.color);
  candleOption.average = assign({}, {
    show: false,
    name: [],
    day: [],
    color: config2.color
  }, candleOption.average);
  opts.extra.candle = candleOption;
  let xAxisData = opts.chartData.xAxisData, xAxisPoints = xAxisData.xAxisPoints, eachSpacing = xAxisData.eachSpacing;
  let calPoints = [];
  context.save();
  let leftNum = -2;
  let rightNum = xAxisPoints.length + 2;
  let leftSpace = 0;
  let rightSpace = opts.width + eachSpacing;
  if (opts._scrollDistance_ && opts._scrollDistance_ !== 0 && opts.enableScroll === true) {
    context.translate(opts._scrollDistance_, 0);
    leftNum = Math.floor(-opts._scrollDistance_ / eachSpacing) - 2;
    rightNum = leftNum + opts.xAxis.itemCount + 4;
    leftSpace = -opts._scrollDistance_ - eachSpacing * 2 + opts.area[3];
    rightSpace = leftSpace + (opts.xAxis.itemCount + 4) * eachSpacing;
  }
  if (candleOption.average.show || seriesMA) {
    seriesMA.forEach(function(eachSeries, seriesIndex) {
      let ranges, minRange, maxRange;
      ranges = [].concat(opts.chartData.yAxisData.ranges[eachSeries.index]);
      minRange = ranges.pop();
      maxRange = ranges.shift();
      var data = eachSeries.data;
      var points = getDataPoints(data, minRange, maxRange, xAxisPoints, eachSpacing, opts, config2, process);
      var splitPointList = splitPoints(points, eachSeries);
      for (let i2 = 0; i2 < splitPointList.length; i2++) {
        let points2 = splitPointList[i2];
        context.beginPath();
        context.setStrokeStyle(eachSeries.color);
        context.setLineWidth(1);
        if (points2.length === 1) {
          context.moveTo(points2[0].x, points2[0].y);
          context.arc(points2[0].x, points2[0].y, 1, 0, 2 * Math.PI);
        } else {
          context.moveTo(points2[0].x, points2[0].y);
          let startPoint = 0;
          for (let j2 = 0; j2 < points2.length; j2++) {
            let item = points2[j2];
            if (startPoint == 0 && item.x > leftSpace) {
              context.moveTo(item.x, item.y);
              startPoint = 1;
            }
            if (j2 > 0 && item.x > leftSpace && item.x < rightSpace) {
              var ctrlPoint = createCurveControlPoints(points2, j2 - 1);
              context.bezierCurveTo(
                ctrlPoint.ctrA.x,
                ctrlPoint.ctrA.y,
                ctrlPoint.ctrB.x,
                ctrlPoint.ctrB.y,
                item.x,
                item.y
              );
            }
          }
          context.moveTo(points2[0].x, points2[0].y);
        }
        context.closePath();
        context.stroke();
      }
    });
  }
  series.forEach(function(eachSeries, seriesIndex) {
    let ranges, minRange, maxRange;
    ranges = [].concat(opts.chartData.yAxisData.ranges[eachSeries.index]);
    minRange = ranges.pop();
    maxRange = ranges.shift();
    var data = eachSeries.data;
    var points = getCandleDataPoints(data, minRange, maxRange, xAxisPoints, eachSpacing, opts, config2, process);
    calPoints.push(points);
    var splitPointList = splitPoints(points, eachSeries);
    for (let i2 = 0; i2 < splitPointList[0].length; i2++) {
      if (i2 > leftNum && i2 < rightNum) {
        let item = splitPointList[0][i2];
        context.beginPath();
        if (data[i2][1] - data[i2][0] > 0) {
          context.setStrokeStyle(candleOption.color.upLine);
          context.setFillStyle(candleOption.color.upFill);
          context.setLineWidth(1 * opts.pix);
          context.moveTo(item[3].x, item[3].y);
          context.lineTo(item[1].x, item[1].y);
          context.lineTo(item[1].x - eachSpacing / 4, item[1].y);
          context.lineTo(item[0].x - eachSpacing / 4, item[0].y);
          context.lineTo(item[0].x, item[0].y);
          context.lineTo(item[2].x, item[2].y);
          context.lineTo(item[0].x, item[0].y);
          context.lineTo(item[0].x + eachSpacing / 4, item[0].y);
          context.lineTo(item[1].x + eachSpacing / 4, item[1].y);
          context.lineTo(item[1].x, item[1].y);
          context.moveTo(item[3].x, item[3].y);
        } else {
          context.setStrokeStyle(candleOption.color.downLine);
          context.setFillStyle(candleOption.color.downFill);
          context.setLineWidth(1 * opts.pix);
          context.moveTo(item[3].x, item[3].y);
          context.lineTo(item[0].x, item[0].y);
          context.lineTo(item[0].x - eachSpacing / 4, item[0].y);
          context.lineTo(item[1].x - eachSpacing / 4, item[1].y);
          context.lineTo(item[1].x, item[1].y);
          context.lineTo(item[2].x, item[2].y);
          context.lineTo(item[1].x, item[1].y);
          context.lineTo(item[1].x + eachSpacing / 4, item[1].y);
          context.lineTo(item[0].x + eachSpacing / 4, item[0].y);
          context.lineTo(item[0].x, item[0].y);
          context.moveTo(item[3].x, item[3].y);
        }
        context.closePath();
        context.fill();
        context.stroke();
      }
    }
  });
  context.restore();
  return {
    xAxisPoints,
    calPoints,
    eachSpacing
  };
}
function drawAreaDataPoints(series, opts, config2, context) {
  var process = arguments.length > 4 && arguments[4] !== void 0 ? arguments[4] : 1;
  var areaOption = assign({}, {
    type: "straight",
    opacity: 0.2,
    addLine: false,
    width: 2,
    gradient: false
  }, opts.extra.area);
  let xAxisData = opts.chartData.xAxisData, xAxisPoints = xAxisData.xAxisPoints, eachSpacing = xAxisData.eachSpacing;
  let endY = opts.height - opts.area[2];
  let calPoints = [];
  context.save();
  let leftSpace = 0;
  let rightSpace = opts.width + eachSpacing;
  if (opts._scrollDistance_ && opts._scrollDistance_ !== 0 && opts.enableScroll === true) {
    context.translate(opts._scrollDistance_, 0);
    leftSpace = -opts._scrollDistance_ - eachSpacing * 2 + opts.area[3];
    rightSpace = leftSpace + (opts.xAxis.itemCount + 4) * eachSpacing;
  }
  series.forEach(function(eachSeries, seriesIndex) {
    let ranges, minRange, maxRange;
    ranges = [].concat(opts.chartData.yAxisData.ranges[eachSeries.index]);
    minRange = ranges.pop();
    maxRange = ranges.shift();
    let data = eachSeries.data;
    let points = getDataPoints(data, minRange, maxRange, xAxisPoints, eachSpacing, opts, config2, process);
    calPoints.push(points);
    let splitPointList = splitPoints(points, eachSeries);
    for (let i2 = 0; i2 < splitPointList.length; i2++) {
      let points2 = splitPointList[i2];
      context.beginPath();
      context.setStrokeStyle(hexToRgb(eachSeries.color, areaOption.opacity));
      if (areaOption.gradient) {
        let gradient = context.createLinearGradient(0, opts.area[0], 0, opts.height - opts.area[2]);
        gradient.addColorStop("0", hexToRgb(eachSeries.color, areaOption.opacity));
        gradient.addColorStop("1.0", hexToRgb("#FFFFFF", 0.1));
        context.setFillStyle(gradient);
      } else {
        context.setFillStyle(hexToRgb(eachSeries.color, areaOption.opacity));
      }
      context.setLineWidth(areaOption.width * opts.pix);
      if (points2.length > 1) {
        let firstPoint = points2[0];
        let lastPoint = points2[points2.length - 1];
        context.moveTo(firstPoint.x, firstPoint.y);
        let startPoint = 0;
        if (areaOption.type === "curve") {
          for (let j2 = 0; j2 < points2.length; j2++) {
            let item = points2[j2];
            if (startPoint == 0 && item.x > leftSpace) {
              context.moveTo(item.x, item.y);
              startPoint = 1;
            }
            if (j2 > 0 && item.x > leftSpace && item.x < rightSpace) {
              let ctrlPoint = createCurveControlPoints(points2, j2 - 1);
              context.bezierCurveTo(ctrlPoint.ctrA.x, ctrlPoint.ctrA.y, ctrlPoint.ctrB.x, ctrlPoint.ctrB.y, item.x, item.y);
            }
          }
        }
        if (areaOption.type === "straight") {
          for (let j2 = 0; j2 < points2.length; j2++) {
            let item = points2[j2];
            if (startPoint == 0 && item.x > leftSpace) {
              context.moveTo(item.x, item.y);
              startPoint = 1;
            }
            if (j2 > 0 && item.x > leftSpace && item.x < rightSpace) {
              context.lineTo(item.x, item.y);
            }
          }
        }
        if (areaOption.type === "step") {
          for (let j2 = 0; j2 < points2.length; j2++) {
            let item = points2[j2];
            if (startPoint == 0 && item.x > leftSpace) {
              context.moveTo(item.x, item.y);
              startPoint = 1;
            }
            if (j2 > 0 && item.x > leftSpace && item.x < rightSpace) {
              context.lineTo(item.x, points2[j2 - 1].y);
              context.lineTo(item.x, item.y);
            }
          }
        }
        context.lineTo(lastPoint.x, endY);
        context.lineTo(firstPoint.x, endY);
        context.lineTo(firstPoint.x, firstPoint.y);
      } else {
        let item = points2[0];
        context.moveTo(item.x - eachSpacing / 2, item.y);
        context.lineTo(item.x + eachSpacing / 2, item.y);
        context.lineTo(item.x + eachSpacing / 2, endY);
        context.lineTo(item.x - eachSpacing / 2, endY);
        context.moveTo(item.x - eachSpacing / 2, item.y);
      }
      context.closePath();
      context.fill();
      if (areaOption.addLine) {
        if (eachSeries.lineType == "dash") {
          let dashLength = eachSeries.dashLength ? eachSeries.dashLength : 8;
          dashLength *= opts.pix;
          context.setLineDash([dashLength, dashLength]);
        }
        context.beginPath();
        context.setStrokeStyle(eachSeries.color);
        context.setLineWidth(areaOption.width * opts.pix);
        if (points2.length === 1) {
          context.moveTo(points2[0].x, points2[0].y);
          context.arc(points2[0].x, points2[0].y, 1, 0, 2 * Math.PI);
        } else {
          context.moveTo(points2[0].x, points2[0].y);
          let startPoint = 0;
          if (areaOption.type === "curve") {
            for (let j2 = 0; j2 < points2.length; j2++) {
              let item = points2[j2];
              if (startPoint == 0 && item.x > leftSpace) {
                context.moveTo(item.x, item.y);
                startPoint = 1;
              }
              if (j2 > 0 && item.x > leftSpace && item.x < rightSpace) {
                let ctrlPoint = createCurveControlPoints(points2, j2 - 1);
                context.bezierCurveTo(ctrlPoint.ctrA.x, ctrlPoint.ctrA.y, ctrlPoint.ctrB.x, ctrlPoint.ctrB.y, item.x, item.y);
              }
            }
          }
          if (areaOption.type === "straight") {
            for (let j2 = 0; j2 < points2.length; j2++) {
              let item = points2[j2];
              if (startPoint == 0 && item.x > leftSpace) {
                context.moveTo(item.x, item.y);
                startPoint = 1;
              }
              if (j2 > 0 && item.x > leftSpace && item.x < rightSpace) {
                context.lineTo(item.x, item.y);
              }
            }
          }
          if (areaOption.type === "step") {
            for (let j2 = 0; j2 < points2.length; j2++) {
              let item = points2[j2];
              if (startPoint == 0 && item.x > leftSpace) {
                context.moveTo(item.x, item.y);
                startPoint = 1;
              }
              if (j2 > 0 && item.x > leftSpace && item.x < rightSpace) {
                context.lineTo(item.x, points2[j2 - 1].y);
                context.lineTo(item.x, item.y);
              }
            }
          }
          context.moveTo(points2[0].x, points2[0].y);
        }
        context.stroke();
        context.setLineDash([]);
      }
    }
    if (opts.dataPointShape !== false) {
      drawPointShape(points, eachSeries.color, eachSeries.pointShape, context, opts);
    }
  });
  if (opts.dataLabel !== false && process === 1) {
    series.forEach(function(eachSeries, seriesIndex) {
      let ranges, minRange, maxRange;
      ranges = [].concat(opts.chartData.yAxisData.ranges[eachSeries.index]);
      minRange = ranges.pop();
      maxRange = ranges.shift();
      var data = eachSeries.data;
      var points = getDataPoints(data, minRange, maxRange, xAxisPoints, eachSpacing, opts, config2, process);
      drawPointText(points, eachSeries, config2, context, opts);
    });
  }
  context.restore();
  return {
    xAxisPoints,
    calPoints,
    eachSpacing
  };
}
function drawScatterDataPoints(series, opts, config2, context) {
  var process = arguments.length > 4 && arguments[4] !== void 0 ? arguments[4] : 1;
  assign({}, {
    type: "circle"
  }, opts.extra.scatter);
  let xAxisData = opts.chartData.xAxisData, xAxisPoints = xAxisData.xAxisPoints, eachSpacing = xAxisData.eachSpacing;
  var calPoints = [];
  context.save();
  let leftSpace = 0;
  opts.width + eachSpacing;
  if (opts._scrollDistance_ && opts._scrollDistance_ !== 0 && opts.enableScroll === true) {
    context.translate(opts._scrollDistance_, 0);
    leftSpace = -opts._scrollDistance_ - eachSpacing * 2 + opts.area[3];
    leftSpace + (opts.xAxis.itemCount + 4) * eachSpacing;
  }
  series.forEach(function(eachSeries, seriesIndex) {
    let ranges, minRange, maxRange;
    ranges = [].concat(opts.chartData.yAxisData.ranges[eachSeries.index]);
    minRange = ranges.pop();
    maxRange = ranges.shift();
    var data = eachSeries.data;
    var points = getDataPoints(data, minRange, maxRange, xAxisPoints, eachSpacing, opts, config2, process);
    context.beginPath();
    context.setStrokeStyle(eachSeries.color);
    context.setFillStyle(eachSeries.color);
    context.setLineWidth(1 * opts.pix);
    var shape = eachSeries.pointShape;
    if (shape === "diamond") {
      points.forEach(function(item, index) {
        if (item !== null) {
          context.moveTo(item.x, item.y - 4.5);
          context.lineTo(item.x - 4.5, item.y);
          context.lineTo(item.x, item.y + 4.5);
          context.lineTo(item.x + 4.5, item.y);
          context.lineTo(item.x, item.y - 4.5);
        }
      });
    } else if (shape === "circle") {
      points.forEach(function(item, index) {
        if (item !== null) {
          context.moveTo(item.x + 2.5 * opts.pix, item.y);
          context.arc(item.x, item.y, 3 * opts.pix, 0, 2 * Math.PI, false);
        }
      });
    } else if (shape === "square") {
      points.forEach(function(item, index) {
        if (item !== null) {
          context.moveTo(item.x - 3.5, item.y - 3.5);
          context.rect(item.x - 3.5, item.y - 3.5, 7, 7);
        }
      });
    } else if (shape === "triangle") {
      points.forEach(function(item, index) {
        if (item !== null) {
          context.moveTo(item.x, item.y - 4.5);
          context.lineTo(item.x - 4.5, item.y + 4.5);
          context.lineTo(item.x + 4.5, item.y + 4.5);
          context.lineTo(item.x, item.y - 4.5);
        }
      });
    } else if (shape === "triangle") {
      return;
    }
    context.closePath();
    context.fill();
    context.stroke();
  });
  if (opts.dataLabel !== false && process === 1) {
    series.forEach(function(eachSeries, seriesIndex) {
      let ranges, minRange, maxRange;
      ranges = [].concat(opts.chartData.yAxisData.ranges[eachSeries.index]);
      minRange = ranges.pop();
      maxRange = ranges.shift();
      var data = eachSeries.data;
      var points = getDataPoints(data, minRange, maxRange, xAxisPoints, eachSpacing, opts, config2, process);
      drawPointText(points, eachSeries, config2, context, opts);
    });
  }
  context.restore();
  return {
    xAxisPoints,
    calPoints,
    eachSpacing
  };
}
function drawBubbleDataPoints(series, opts, config2, context) {
  var process = arguments.length > 4 && arguments[4] !== void 0 ? arguments[4] : 1;
  var bubbleOption = assign({}, {
    opacity: 1,
    border: 2
  }, opts.extra.bubble);
  let xAxisData = opts.chartData.xAxisData, xAxisPoints = xAxisData.xAxisPoints, eachSpacing = xAxisData.eachSpacing;
  var calPoints = [];
  context.save();
  let leftSpace = 0;
  opts.width + eachSpacing;
  if (opts._scrollDistance_ && opts._scrollDistance_ !== 0 && opts.enableScroll === true) {
    context.translate(opts._scrollDistance_, 0);
    leftSpace = -opts._scrollDistance_ - eachSpacing * 2 + opts.area[3];
    leftSpace + (opts.xAxis.itemCount + 4) * eachSpacing;
  }
  series.forEach(function(eachSeries, seriesIndex) {
    let ranges, minRange, maxRange;
    ranges = [].concat(opts.chartData.yAxisData.ranges[eachSeries.index]);
    minRange = ranges.pop();
    maxRange = ranges.shift();
    var data = eachSeries.data;
    var points = getDataPoints(data, minRange, maxRange, xAxisPoints, eachSpacing, opts, config2, process);
    context.beginPath();
    context.setStrokeStyle(eachSeries.color);
    context.setLineWidth(bubbleOption.border * opts.pix);
    context.setFillStyle(hexToRgb(eachSeries.color, bubbleOption.opacity));
    points.forEach(function(item, index) {
      context.moveTo(item.x + item.r, item.y);
      context.arc(item.x, item.y, item.r * opts.pix, 0, 2 * Math.PI, false);
    });
    context.closePath();
    context.fill();
    context.stroke();
    if (opts.dataLabel !== false && process === 1) {
      points.forEach(function(item, index) {
        context.beginPath();
        var fontSize = series.textSize * opts.pix || config2.fontSize;
        context.setFontSize(fontSize);
        context.setFillStyle(series.textColor || "#FFFFFF");
        context.setTextAlign("center");
        context.fillText(String(item.t), item.x, item.y + fontSize / 2);
        context.closePath();
        context.stroke();
        context.setTextAlign("left");
      });
    }
  });
  context.restore();
  return {
    xAxisPoints,
    calPoints,
    eachSpacing
  };
}
function drawLineDataPoints(series, opts, config2, context) {
  var process = arguments.length > 4 && arguments[4] !== void 0 ? arguments[4] : 1;
  var lineOption = assign({}, {
    type: "straight",
    width: 2
  }, opts.extra.line);
  lineOption.width *= opts.pix;
  let xAxisData = opts.chartData.xAxisData, xAxisPoints = xAxisData.xAxisPoints, eachSpacing = xAxisData.eachSpacing;
  var calPoints = [];
  context.save();
  let leftSpace = 0;
  let rightSpace = opts.width + eachSpacing;
  if (opts._scrollDistance_ && opts._scrollDistance_ !== 0 && opts.enableScroll === true) {
    context.translate(opts._scrollDistance_, 0);
    leftSpace = -opts._scrollDistance_ - eachSpacing * 2 + opts.area[3];
    rightSpace = leftSpace + (opts.xAxis.itemCount + 4) * eachSpacing;
  }
  series.forEach(function(eachSeries, seriesIndex) {
    let ranges, minRange, maxRange;
    ranges = [].concat(opts.chartData.yAxisData.ranges[eachSeries.index]);
    minRange = ranges.pop();
    maxRange = ranges.shift();
    var data = eachSeries.data;
    var points = getDataPoints(data, minRange, maxRange, xAxisPoints, eachSpacing, opts, config2, process);
    calPoints.push(points);
    var splitPointList = splitPoints(points, eachSeries);
    if (eachSeries.lineType == "dash") {
      let dashLength = eachSeries.dashLength ? eachSeries.dashLength : 8;
      dashLength *= opts.pix;
      context.setLineDash([dashLength, dashLength]);
    }
    context.beginPath();
    context.setStrokeStyle(eachSeries.color);
    context.setLineWidth(lineOption.width);
    splitPointList.forEach(function(points2, index) {
      if (points2.length === 1) {
        context.moveTo(points2[0].x, points2[0].y);
        context.arc(points2[0].x, points2[0].y, 1, 0, 2 * Math.PI);
      } else {
        context.moveTo(points2[0].x, points2[0].y);
        let startPoint = 0;
        if (lineOption.type === "curve") {
          for (let j2 = 0; j2 < points2.length; j2++) {
            let item = points2[j2];
            if (startPoint == 0 && item.x > leftSpace) {
              context.moveTo(item.x, item.y);
              startPoint = 1;
            }
            if (j2 > 0 && item.x > leftSpace && item.x < rightSpace) {
              var ctrlPoint = createCurveControlPoints(points2, j2 - 1);
              context.bezierCurveTo(ctrlPoint.ctrA.x, ctrlPoint.ctrA.y, ctrlPoint.ctrB.x, ctrlPoint.ctrB.y, item.x, item.y);
            }
          }
        }
        if (lineOption.type === "straight") {
          for (let j2 = 0; j2 < points2.length; j2++) {
            let item = points2[j2];
            if (startPoint == 0 && item.x > leftSpace) {
              context.moveTo(item.x, item.y);
              startPoint = 1;
            }
            if (j2 > 0 && item.x > leftSpace && item.x < rightSpace) {
              context.lineTo(item.x, item.y);
            }
          }
        }
        if (lineOption.type === "step") {
          for (let j2 = 0; j2 < points2.length; j2++) {
            let item = points2[j2];
            if (startPoint == 0 && item.x > leftSpace) {
              context.moveTo(item.x, item.y);
              startPoint = 1;
            }
            if (j2 > 0 && item.x > leftSpace && item.x < rightSpace) {
              context.lineTo(item.x, points2[j2 - 1].y);
              context.lineTo(item.x, item.y);
            }
          }
        }
        context.moveTo(points2[0].x, points2[0].y);
      }
    });
    context.stroke();
    context.setLineDash([]);
    if (opts.dataPointShape !== false) {
      drawPointShape(points, eachSeries.color, eachSeries.pointShape, context, opts);
    }
  });
  if (opts.dataLabel !== false && process === 1) {
    series.forEach(function(eachSeries, seriesIndex) {
      let ranges, minRange, maxRange;
      ranges = [].concat(opts.chartData.yAxisData.ranges[eachSeries.index]);
      minRange = ranges.pop();
      maxRange = ranges.shift();
      var data = eachSeries.data;
      var points = getDataPoints(data, minRange, maxRange, xAxisPoints, eachSpacing, opts, config2, process);
      drawPointText(points, eachSeries, config2, context, opts);
    });
  }
  context.restore();
  return {
    xAxisPoints,
    calPoints,
    eachSpacing
  };
}
function drawMixDataPoints(series, opts, config2, context) {
  let process = arguments.length > 4 && arguments[4] !== void 0 ? arguments[4] : 1;
  let xAxisData = opts.chartData.xAxisData, xAxisPoints = xAxisData.xAxisPoints, eachSpacing = xAxisData.eachSpacing;
  let columnOption = assign({}, {
    width: eachSpacing / 2,
    barBorderCircle: false,
    barBorderRadius: [],
    seriesGap: 2,
    linearType: "none",
    linearOpacity: 1,
    customColor: [],
    colorStop: 0
  }, opts.extra.mix.column);
  let areaOption = assign({}, {
    opacity: 0.2,
    gradient: false
  }, opts.extra.mix.area);
  let endY = opts.height - opts.area[2];
  let calPoints = [];
  var columnIndex = 0;
  var columnLength = 0;
  series.forEach(function(eachSeries, seriesIndex) {
    if (eachSeries.type == "column") {
      columnLength += 1;
    }
  });
  context.save();
  let leftNum = -2;
  let rightNum = xAxisPoints.length + 2;
  let leftSpace = 0;
  let rightSpace = opts.width + eachSpacing;
  if (opts._scrollDistance_ && opts._scrollDistance_ !== 0 && opts.enableScroll === true) {
    context.translate(opts._scrollDistance_, 0);
    leftNum = Math.floor(-opts._scrollDistance_ / eachSpacing) - 2;
    rightNum = leftNum + opts.xAxis.itemCount + 4;
    leftSpace = -opts._scrollDistance_ - eachSpacing * 2 + opts.area[3];
    rightSpace = leftSpace + (opts.xAxis.itemCount + 4) * eachSpacing;
  }
  columnOption.customColor = fillCustomColor(columnOption.linearType, columnOption.customColor, series, config2);
  series.forEach(function(eachSeries, seriesIndex) {
    let ranges, minRange, maxRange;
    ranges = [].concat(opts.chartData.yAxisData.ranges[eachSeries.index]);
    minRange = ranges.pop();
    maxRange = ranges.shift();
    var data = eachSeries.data;
    var points = getDataPoints(data, minRange, maxRange, xAxisPoints, eachSpacing, opts, config2, process);
    calPoints.push(points);
    if (eachSeries.type == "column") {
      points = fixColumeData(points, eachSpacing, columnLength, columnIndex, config2, opts);
      for (let i2 = 0; i2 < points.length; i2++) {
        let item = points[i2];
        if (item !== null && i2 > leftNum && i2 < rightNum) {
          var startX = item.x - item.width / 2;
          opts.height - item.y - opts.area[2];
          context.beginPath();
          var fillColor = item.color || eachSeries.color;
          var strokeColor = item.color || eachSeries.color;
          if (columnOption.linearType !== "none") {
            var grd = context.createLinearGradient(startX, item.y, startX, opts.height - opts.area[2]);
            if (columnOption.linearType == "opacity") {
              grd.addColorStop(0, hexToRgb(fillColor, columnOption.linearOpacity));
              grd.addColorStop(1, hexToRgb(fillColor, 1));
            } else {
              grd.addColorStop(0, hexToRgb(columnOption.customColor[eachSeries.linearIndex], columnOption.linearOpacity));
              grd.addColorStop(columnOption.colorStop, hexToRgb(columnOption.customColor[eachSeries.linearIndex], columnOption.linearOpacity));
              grd.addColorStop(1, hexToRgb(fillColor, 1));
            }
            fillColor = grd;
          }
          if (columnOption.barBorderRadius && columnOption.barBorderRadius.length === 4 || columnOption.barBorderCircle) {
            const left = startX;
            const top = item.y;
            const width = item.width;
            const height = opts.height - opts.area[2] - item.y;
            if (columnOption.barBorderCircle) {
              columnOption.barBorderRadius = [width / 2, width / 2, 0, 0];
            }
            let [r0, r1, r2, r3] = columnOption.barBorderRadius;
            let minRadius = Math.min(width / 2, height / 2);
            r0 = r0 > minRadius ? minRadius : r0;
            r1 = r1 > minRadius ? minRadius : r1;
            r2 = r2 > minRadius ? minRadius : r2;
            r3 = r3 > minRadius ? minRadius : r3;
            r0 = r0 < 0 ? 0 : r0;
            r1 = r1 < 0 ? 0 : r1;
            r2 = r2 < 0 ? 0 : r2;
            r3 = r3 < 0 ? 0 : r3;
            context.arc(left + r0, top + r0, r0, -Math.PI, -Math.PI / 2);
            context.arc(left + width - r1, top + r1, r1, -Math.PI / 2, 0);
            context.arc(left + width - r2, top + height - r2, r2, 0, Math.PI / 2);
            context.arc(left + r3, top + height - r3, r3, Math.PI / 2, Math.PI);
          } else {
            context.moveTo(startX, item.y);
            context.lineTo(startX + item.width, item.y);
            context.lineTo(startX + item.width, opts.height - opts.area[2]);
            context.lineTo(startX, opts.height - opts.area[2]);
            context.lineTo(startX, item.y);
            context.setLineWidth(1);
            context.setStrokeStyle(strokeColor);
          }
          context.setFillStyle(fillColor);
          context.closePath();
          context.fill();
        }
      }
      columnIndex += 1;
    }
    if (eachSeries.type == "area") {
      let splitPointList2 = splitPoints(points, eachSeries);
      for (let i2 = 0; i2 < splitPointList2.length; i2++) {
        let points2 = splitPointList2[i2];
        context.beginPath();
        context.setStrokeStyle(eachSeries.color);
        context.setStrokeStyle(hexToRgb(eachSeries.color, areaOption.opacity));
        if (areaOption.gradient) {
          let gradient = context.createLinearGradient(0, opts.area[0], 0, opts.height - opts.area[2]);
          gradient.addColorStop("0", hexToRgb(eachSeries.color, areaOption.opacity));
          gradient.addColorStop("1.0", hexToRgb("#FFFFFF", 0.1));
          context.setFillStyle(gradient);
        } else {
          context.setFillStyle(hexToRgb(eachSeries.color, areaOption.opacity));
        }
        context.setLineWidth(2 * opts.pix);
        if (points2.length > 1) {
          var firstPoint = points2[0];
          let lastPoint = points2[points2.length - 1];
          context.moveTo(firstPoint.x, firstPoint.y);
          let startPoint = 0;
          if (eachSeries.style === "curve") {
            for (let j2 = 0; j2 < points2.length; j2++) {
              let item = points2[j2];
              if (startPoint == 0 && item.x > leftSpace) {
                context.moveTo(item.x, item.y);
                startPoint = 1;
              }
              if (j2 > 0 && item.x > leftSpace && item.x < rightSpace) {
                var ctrlPoint = createCurveControlPoints(points2, j2 - 1);
                context.bezierCurveTo(ctrlPoint.ctrA.x, ctrlPoint.ctrA.y, ctrlPoint.ctrB.x, ctrlPoint.ctrB.y, item.x, item.y);
              }
            }
          } else {
            for (let j2 = 0; j2 < points2.length; j2++) {
              let item = points2[j2];
              if (startPoint == 0 && item.x > leftSpace) {
                context.moveTo(item.x, item.y);
                startPoint = 1;
              }
              if (j2 > 0 && item.x > leftSpace && item.x < rightSpace) {
                context.lineTo(item.x, item.y);
              }
            }
          }
          context.lineTo(lastPoint.x, endY);
          context.lineTo(firstPoint.x, endY);
          context.lineTo(firstPoint.x, firstPoint.y);
        } else {
          let item = points2[0];
          context.moveTo(item.x - eachSpacing / 2, item.y);
          context.lineTo(item.x + eachSpacing / 2, item.y);
          context.lineTo(item.x + eachSpacing / 2, endY);
          context.lineTo(item.x - eachSpacing / 2, endY);
          context.moveTo(item.x - eachSpacing / 2, item.y);
        }
        context.closePath();
        context.fill();
      }
    }
    if (eachSeries.type == "line") {
      var splitPointList = splitPoints(points, eachSeries);
      splitPointList.forEach(function(points2, index) {
        if (eachSeries.lineType == "dash") {
          let dashLength = eachSeries.dashLength ? eachSeries.dashLength : 8;
          dashLength *= opts.pix;
          context.setLineDash([dashLength, dashLength]);
        }
        context.beginPath();
        context.setStrokeStyle(eachSeries.color);
        context.setLineWidth(2 * opts.pix);
        if (points2.length === 1) {
          context.moveTo(points2[0].x, points2[0].y);
          context.arc(points2[0].x, points2[0].y, 1, 0, 2 * Math.PI);
        } else {
          context.moveTo(points2[0].x, points2[0].y);
          let startPoint = 0;
          if (eachSeries.style == "curve") {
            for (let j2 = 0; j2 < points2.length; j2++) {
              let item = points2[j2];
              if (startPoint == 0 && item.x > leftSpace) {
                context.moveTo(item.x, item.y);
                startPoint = 1;
              }
              if (j2 > 0 && item.x > leftSpace && item.x < rightSpace) {
                var ctrlPoint2 = createCurveControlPoints(points2, j2 - 1);
                context.bezierCurveTo(
                  ctrlPoint2.ctrA.x,
                  ctrlPoint2.ctrA.y,
                  ctrlPoint2.ctrB.x,
                  ctrlPoint2.ctrB.y,
                  item.x,
                  item.y
                );
              }
            }
          } else {
            for (let j2 = 0; j2 < points2.length; j2++) {
              let item = points2[j2];
              if (startPoint == 0 && item.x > leftSpace) {
                context.moveTo(item.x, item.y);
                startPoint = 1;
              }
              if (j2 > 0 && item.x > leftSpace && item.x < rightSpace) {
                context.lineTo(item.x, item.y);
              }
            }
          }
          context.moveTo(points2[0].x, points2[0].y);
        }
        context.stroke();
        context.setLineDash([]);
      });
    }
    if (eachSeries.type == "point") {
      eachSeries.addPoint = true;
    }
    if (eachSeries.addPoint == true && eachSeries.type !== "column") {
      drawPointShape(points, eachSeries.color, eachSeries.pointShape, context, opts);
    }
  });
  if (opts.dataLabel !== false && process === 1) {
    var columnIndex = 0;
    series.forEach(function(eachSeries, seriesIndex) {
      let ranges, minRange, maxRange;
      ranges = [].concat(opts.chartData.yAxisData.ranges[eachSeries.index]);
      minRange = ranges.pop();
      maxRange = ranges.shift();
      var data = eachSeries.data;
      var points = getDataPoints(data, minRange, maxRange, xAxisPoints, eachSpacing, opts, config2, process);
      if (eachSeries.type !== "column") {
        drawPointText(points, eachSeries, config2, context, opts);
      } else {
        points = fixColumeData(points, eachSpacing, columnLength, columnIndex, config2, opts);
        drawPointText(points, eachSeries, config2, context, opts);
        columnIndex += 1;
      }
    });
  }
  context.restore();
  return {
    xAxisPoints,
    calPoints,
    eachSpacing
  };
}
function drawToolTipBridge(opts, config2, context, process, eachSpacing, xAxisPoints) {
  var toolTipOption = opts.extra.tooltip || {};
  if (toolTipOption.horizentalLine && opts.tooltip && process === 1 && (opts.type == "line" || opts.type == "area" || opts.type == "column" || opts.type == "mount" || opts.type == "candle" || opts.type == "mix")) {
    drawToolTipHorizentalLine(opts, config2, context);
  }
  context.save();
  if (opts._scrollDistance_ && opts._scrollDistance_ !== 0 && opts.enableScroll === true) {
    context.translate(opts._scrollDistance_, 0);
  }
  if (opts.tooltip && opts.tooltip.textList && opts.tooltip.textList.length && process === 1) {
    drawToolTip(opts.tooltip.textList, opts.tooltip.offset, opts, config2, context);
  }
  context.restore();
}
function drawXAxis(categories, opts, config2, context) {
  let xAxisData = opts.chartData.xAxisData, xAxisPoints = xAxisData.xAxisPoints, startX = xAxisData.startX, endX = xAxisData.endX, eachSpacing = xAxisData.eachSpacing;
  var boundaryGap = "center";
  if (opts.type == "bar" || opts.type == "line" || opts.type == "area" || opts.type == "scatter" || opts.type == "bubble") {
    boundaryGap = opts.xAxis.boundaryGap;
  }
  var startY = opts.height - opts.area[2];
  var endY = opts.area[0];
  if (opts.enableScroll && opts.xAxis.scrollShow) {
    var scrollY = opts.height - opts.area[2] + config2.xAxisHeight;
    var scrollScreenWidth = endX - startX;
    var scrollTotalWidth = eachSpacing * (xAxisPoints.length - 1);
    if (opts.type == "mount" && opts.extra && opts.extra.mount && opts.extra.mount.widthRatio && opts.extra.mount.widthRatio > 1) {
      if (opts.extra.mount.widthRatio > 2)
        opts.extra.mount.widthRatio = 2;
      scrollTotalWidth += (opts.extra.mount.widthRatio - 1) * eachSpacing;
    }
    var scrollWidth = scrollScreenWidth * scrollScreenWidth / scrollTotalWidth;
    var scrollLeft = 0;
    if (opts._scrollDistance_) {
      scrollLeft = -opts._scrollDistance_ * scrollScreenWidth / scrollTotalWidth;
    }
    context.beginPath();
    context.setLineCap("round");
    context.setLineWidth(6 * opts.pix);
    context.setStrokeStyle(opts.xAxis.scrollBackgroundColor || "#EFEBEF");
    context.moveTo(startX, scrollY);
    context.lineTo(endX, scrollY);
    context.stroke();
    context.closePath();
    context.beginPath();
    context.setLineCap("round");
    context.setLineWidth(6 * opts.pix);
    context.setStrokeStyle(opts.xAxis.scrollColor || "#A6A6A6");
    context.moveTo(startX + scrollLeft, scrollY);
    context.lineTo(startX + scrollLeft + scrollWidth, scrollY);
    context.stroke();
    context.closePath();
    context.setLineCap("butt");
  }
  context.save();
  if (opts._scrollDistance_ && opts._scrollDistance_ !== 0) {
    context.translate(opts._scrollDistance_, 0);
  }
  if (opts.xAxis.calibration === true) {
    context.setStrokeStyle(opts.xAxis.gridColor || "#cccccc");
    context.setLineCap("butt");
    context.setLineWidth(1 * opts.pix);
    xAxisPoints.forEach(function(item, index) {
      if (index > 0) {
        context.beginPath();
        context.moveTo(item - eachSpacing / 2, startY);
        context.lineTo(item - eachSpacing / 2, startY + 3 * opts.pix);
        context.closePath();
        context.stroke();
      }
    });
  }
  if (opts.xAxis.disableGrid !== true) {
    context.setStrokeStyle(opts.xAxis.gridColor || "#cccccc");
    context.setLineCap("butt");
    context.setLineWidth(1 * opts.pix);
    if (opts.xAxis.gridType == "dash") {
      context.setLineDash([opts.xAxis.dashLength * opts.pix, opts.xAxis.dashLength * opts.pix]);
    }
    opts.xAxis.gridEval = opts.xAxis.gridEval || 1;
    xAxisPoints.forEach(function(item, index) {
      if (index % opts.xAxis.gridEval == 0) {
        context.beginPath();
        context.moveTo(item, startY);
        context.lineTo(item, endY);
        context.stroke();
      }
    });
    context.setLineDash([]);
  }
  if (opts.xAxis.disabled !== true) {
    let maxXAxisListLength = categories.length;
    if (opts.xAxis.labelCount) {
      if (opts.xAxis.itemCount) {
        maxXAxisListLength = Math.ceil(categories.length / opts.xAxis.itemCount * opts.xAxis.labelCount);
      } else {
        maxXAxisListLength = opts.xAxis.labelCount;
      }
      maxXAxisListLength -= 1;
    }
    let ratio = Math.ceil(categories.length / maxXAxisListLength);
    let newCategories = [];
    let cgLength = categories.length;
    for (let i2 = 0; i2 < cgLength; i2++) {
      if (i2 % ratio !== 0) {
        newCategories.push("");
      } else {
        newCategories.push(categories[i2]);
      }
    }
    newCategories[cgLength - 1] = categories[cgLength - 1];
    var xAxisFontSize = opts.xAxis.fontSize * opts.pix || config2.fontSize;
    if (config2._xAxisTextAngle_ === 0) {
      newCategories.forEach(function(item, index) {
        var xitem = opts.xAxis.formatter ? opts.xAxis.formatter(item, index, opts) : item;
        var offset = -measureText(String(xitem), xAxisFontSize, context) / 2;
        if (boundaryGap == "center") {
          offset += eachSpacing / 2;
        }
        var scrollHeight = 0;
        if (opts.xAxis.scrollShow) {
          scrollHeight = 6 * opts.pix;
        }
        context.beginPath();
        context.setFontSize(xAxisFontSize);
        context.setFillStyle(opts.xAxis.fontColor || opts.fontColor);
        context.fillText(String(xitem), xAxisPoints[index] + offset, startY + xAxisFontSize + (config2.xAxisHeight - scrollHeight - xAxisFontSize) / 2);
        context.closePath();
        context.stroke();
      });
    } else {
      newCategories.forEach(function(item, index) {
        var xitem = opts.xAxis.formatter ? opts.xAxis.formatter(item) : item;
        context.save();
        context.beginPath();
        context.setFontSize(xAxisFontSize);
        context.setFillStyle(opts.xAxis.fontColor || opts.fontColor);
        var textWidth = measureText(String(xitem), xAxisFontSize, context);
        var offsetX = xAxisPoints[index];
        if (boundaryGap == "center") {
          offsetX = xAxisPoints[index] + eachSpacing / 2;
        }
        if (opts.xAxis.scrollShow) {
          6 * opts.pix;
        }
        var offsetY = startY + 6 * opts.pix + xAxisFontSize - xAxisFontSize * Math.abs(Math.sin(config2._xAxisTextAngle_));
        if (opts.xAxis.rotateAngle < 0) {
          offsetX -= xAxisFontSize / 2;
          textWidth = 0;
        } else {
          offsetX += xAxisFontSize / 2;
          textWidth = -textWidth;
        }
        context.translate(offsetX, offsetY);
        context.rotate(-1 * config2._xAxisTextAngle_);
        context.fillText(String(xitem), textWidth, 0);
        context.closePath();
        context.stroke();
        context.restore();
      });
    }
  }
  context.restore();
  if (opts.xAxis.axisLine) {
    context.beginPath();
    context.setStrokeStyle(opts.xAxis.axisLineColor);
    context.setLineWidth(1 * opts.pix);
    context.moveTo(startX, opts.height - opts.area[2]);
    context.lineTo(endX, opts.height - opts.area[2]);
    context.stroke();
  }
}
function drawYAxisGrid(categories, opts, config2, context) {
  if (opts.yAxis.disableGrid === true) {
    return;
  }
  let spacingValid = opts.height - opts.area[0] - opts.area[2];
  let eachSpacing = spacingValid / opts.yAxis.splitNumber;
  let startX = opts.area[3];
  let xAxisPoints = opts.chartData.xAxisData.xAxisPoints, xAxiseachSpacing = opts.chartData.xAxisData.eachSpacing;
  let TotalWidth = xAxiseachSpacing * (xAxisPoints.length - 1);
  if (opts.type == "mount" && opts.extra && opts.extra.mount && opts.extra.mount.widthRatio && opts.extra.mount.widthRatio > 1) {
    if (opts.extra.mount.widthRatio > 2)
      opts.extra.mount.widthRatio = 2;
    TotalWidth += (opts.extra.mount.widthRatio - 1) * xAxiseachSpacing;
  }
  let endX = startX + TotalWidth;
  let points = [];
  let startY = 1;
  if (opts.xAxis.axisLine === false) {
    startY = 0;
  }
  for (let i2 = startY; i2 < opts.yAxis.splitNumber + 1; i2++) {
    points.push(opts.height - opts.area[2] - eachSpacing * i2);
  }
  context.save();
  if (opts._scrollDistance_ && opts._scrollDistance_ !== 0) {
    context.translate(opts._scrollDistance_, 0);
  }
  if (opts.yAxis.gridType == "dash") {
    context.setLineDash([opts.yAxis.dashLength * opts.pix, opts.yAxis.dashLength * opts.pix]);
  }
  context.setStrokeStyle(opts.yAxis.gridColor);
  context.setLineWidth(1 * opts.pix);
  points.forEach(function(item, index) {
    context.beginPath();
    context.moveTo(startX, item);
    context.lineTo(endX, item);
    context.stroke();
  });
  context.setLineDash([]);
  context.restore();
}
function drawYAxis(series, opts, config2, context) {
  if (opts.yAxis.disabled === true) {
    return;
  }
  var spacingValid = opts.height - opts.area[0] - opts.area[2];
  var eachSpacing = spacingValid / opts.yAxis.splitNumber;
  var startX = opts.area[3];
  var endX = opts.width - opts.area[1];
  var endY = opts.height - opts.area[2];
  var fillEndY = endY + config2.xAxisHeight;
  if (opts.xAxis.scrollShow) {
    fillEndY -= 3 * opts.pix;
  }
  if (opts.xAxis.rotateLabel) {
    fillEndY = opts.height - opts.area[2] + opts.fontSize * opts.pix / 2;
  }
  context.beginPath();
  context.setFillStyle(opts.background);
  if (opts.enableScroll == true && opts.xAxis.scrollPosition && opts.xAxis.scrollPosition !== "left") {
    context.fillRect(0, 0, startX, fillEndY);
  }
  if (opts.enableScroll == true && opts.xAxis.scrollPosition && opts.xAxis.scrollPosition !== "right") {
    context.fillRect(endX, 0, opts.width, fillEndY);
  }
  context.closePath();
  context.stroke();
  let tStartLeft = opts.area[3];
  let tStartRight = opts.width - opts.area[1];
  let tStartCenter = opts.area[3] + (opts.width - opts.area[1] - opts.area[3]) / 2;
  if (opts.yAxis.data) {
    for (let i2 = 0; i2 < opts.yAxis.data.length; i2++) {
      let yData = opts.yAxis.data[i2];
      var points = [];
      if (yData.type === "categories") {
        for (let i3 = 0; i3 <= yData.categories.length; i3++) {
          points.push(opts.area[0] + spacingValid / yData.categories.length / 2 + spacingValid / yData.categories.length * i3);
        }
      } else {
        for (let i3 = 0; i3 <= opts.yAxis.splitNumber; i3++) {
          points.push(opts.area[0] + eachSpacing * i3);
        }
      }
      if (yData.disabled !== true) {
        let rangesFormat = opts.chartData.yAxisData.rangesFormat[i2];
        let yAxisFontSize = yData.fontSize ? yData.fontSize * opts.pix : config2.fontSize;
        let yAxisWidth = opts.chartData.yAxisData.yAxisWidth[i2];
        let textAlign = yData.textAlign || "right";
        rangesFormat.forEach(function(item, index) {
          var pos = points[index];
          context.beginPath();
          context.setFontSize(yAxisFontSize);
          context.setLineWidth(1 * opts.pix);
          context.setStrokeStyle(yData.axisLineColor || "#cccccc");
          context.setFillStyle(yData.fontColor || opts.fontColor);
          let tmpstrat = 0;
          let gapwidth = 4 * opts.pix;
          if (yAxisWidth.position == "left") {
            if (yData.calibration == true) {
              context.moveTo(tStartLeft, pos);
              context.lineTo(tStartLeft - 3 * opts.pix, pos);
              gapwidth += 3 * opts.pix;
            }
            switch (textAlign) {
              case "left":
                context.setTextAlign("left");
                tmpstrat = tStartLeft - yAxisWidth.width;
                break;
              case "right":
                context.setTextAlign("right");
                tmpstrat = tStartLeft - gapwidth;
                break;
              default:
                context.setTextAlign("center");
                tmpstrat = tStartLeft - yAxisWidth.width / 2;
            }
            context.fillText(String(item), tmpstrat, pos + yAxisFontSize / 2 - 3 * opts.pix);
          } else if (yAxisWidth.position == "right") {
            if (yData.calibration == true) {
              context.moveTo(tStartRight, pos);
              context.lineTo(tStartRight + 3 * opts.pix, pos);
              gapwidth += 3 * opts.pix;
            }
            switch (textAlign) {
              case "left":
                context.setTextAlign("left");
                tmpstrat = tStartRight + gapwidth;
                break;
              case "right":
                context.setTextAlign("right");
                tmpstrat = tStartRight + yAxisWidth.width;
                break;
              default:
                context.setTextAlign("center");
                tmpstrat = tStartRight + yAxisWidth.width / 2;
            }
            context.fillText(String(item), tmpstrat, pos + yAxisFontSize / 2 - 3 * opts.pix);
          } else if (yAxisWidth.position == "center") {
            if (yData.calibration == true) {
              context.moveTo(tStartCenter, pos);
              context.lineTo(tStartCenter - 3 * opts.pix, pos);
              gapwidth += 3 * opts.pix;
            }
            switch (textAlign) {
              case "left":
                context.setTextAlign("left");
                tmpstrat = tStartCenter - yAxisWidth.width;
                break;
              case "right":
                context.setTextAlign("right");
                tmpstrat = tStartCenter - gapwidth;
                break;
              default:
                context.setTextAlign("center");
                tmpstrat = tStartCenter - yAxisWidth.width / 2;
            }
            context.fillText(String(item), tmpstrat, pos + yAxisFontSize / 2 - 3 * opts.pix);
          }
          context.closePath();
          context.stroke();
          context.setTextAlign("left");
        });
        if (yData.axisLine !== false) {
          context.beginPath();
          context.setStrokeStyle(yData.axisLineColor || "#cccccc");
          context.setLineWidth(1 * opts.pix);
          if (yAxisWidth.position == "left") {
            context.moveTo(tStartLeft, opts.height - opts.area[2]);
            context.lineTo(tStartLeft, opts.area[0]);
          } else if (yAxisWidth.position == "right") {
            context.moveTo(tStartRight, opts.height - opts.area[2]);
            context.lineTo(tStartRight, opts.area[0]);
          } else if (yAxisWidth.position == "center") {
            context.moveTo(tStartCenter, opts.height - opts.area[2]);
            context.lineTo(tStartCenter, opts.area[0]);
          }
          context.stroke();
        }
        if (opts.yAxis.showTitle) {
          let titleFontSize = yData.titleFontSize * opts.pix || config2.fontSize;
          let title = yData.title;
          context.beginPath();
          context.setFontSize(titleFontSize);
          context.setFillStyle(yData.titleFontColor || opts.fontColor);
          if (yAxisWidth.position == "left") {
            context.fillText(title, tStartLeft - measureText(title, titleFontSize, context) / 2 + (yData.titleOffsetX || 0), opts.area[0] - (10 - (yData.titleOffsetY || 0)) * opts.pix);
          } else if (yAxisWidth.position == "right") {
            context.fillText(title, tStartRight - measureText(title, titleFontSize, context) / 2 + (yData.titleOffsetX || 0), opts.area[0] - (10 - (yData.titleOffsetY || 0)) * opts.pix);
          } else if (yAxisWidth.position == "center") {
            context.fillText(title, tStartCenter - measureText(title, titleFontSize, context) / 2 + (yData.titleOffsetX || 0), opts.area[0] - (10 - (yData.titleOffsetY || 0)) * opts.pix);
          }
          context.closePath();
          context.stroke();
        }
        if (yAxisWidth.position == "left") {
          tStartLeft -= yAxisWidth.width + opts.yAxis.padding * opts.pix;
        } else {
          tStartRight += yAxisWidth.width + opts.yAxis.padding * opts.pix;
        }
      }
    }
  }
}
function drawLegend(series, opts, config2, context, chartData) {
  if (opts.legend.show === false) {
    return;
  }
  let legendData = chartData.legendData;
  let legendList = legendData.points;
  let legendArea = legendData.area;
  let padding = opts.legend.padding * opts.pix;
  let fontSize = opts.legend.fontSize * opts.pix;
  let shapeWidth = 15 * opts.pix;
  let shapeRight = 5 * opts.pix;
  let itemGap = opts.legend.itemGap * opts.pix;
  let lineHeight = Math.max(opts.legend.lineHeight * opts.pix, fontSize);
  context.beginPath();
  context.setLineWidth(opts.legend.borderWidth * opts.pix);
  context.setStrokeStyle(opts.legend.borderColor);
  context.setFillStyle(opts.legend.backgroundColor);
  context.moveTo(legendArea.start.x, legendArea.start.y);
  context.rect(legendArea.start.x, legendArea.start.y, legendArea.width, legendArea.height);
  context.closePath();
  context.fill();
  context.stroke();
  legendList.forEach(function(itemList, listIndex) {
    let width = 0;
    let height = 0;
    width = legendData.widthArr[listIndex];
    height = legendData.heightArr[listIndex];
    let startX = 0;
    let startY = 0;
    if (opts.legend.position == "top" || opts.legend.position == "bottom") {
      switch (opts.legend.float) {
        case "left":
          startX = legendArea.start.x + padding;
          break;
        case "right":
          startX = legendArea.start.x + legendArea.width - width;
          break;
        default:
          startX = legendArea.start.x + (legendArea.width - width) / 2;
      }
      startY = legendArea.start.y + padding + listIndex * lineHeight;
    } else {
      if (listIndex == 0) {
        width = 0;
      } else {
        width = legendData.widthArr[listIndex - 1];
      }
      startX = legendArea.start.x + padding + width;
      startY = legendArea.start.y + padding + (legendArea.height - height) / 2;
    }
    context.setFontSize(config2.fontSize);
    for (let i2 = 0; i2 < itemList.length; i2++) {
      let item = itemList[i2];
      item.area = [0, 0, 0, 0];
      item.area[0] = startX;
      item.area[1] = startY;
      item.area[3] = startY + lineHeight;
      context.beginPath();
      context.setLineWidth(1 * opts.pix);
      context.setStrokeStyle(item.show ? item.color : opts.legend.hiddenColor);
      context.setFillStyle(item.show ? item.color : opts.legend.hiddenColor);
      switch (item.legendShape) {
        case "line":
          context.moveTo(startX, startY + 0.5 * lineHeight - 2 * opts.pix);
          context.fillRect(startX, startY + 0.5 * lineHeight - 2 * opts.pix, 15 * opts.pix, 4 * opts.pix);
          break;
        case "triangle":
          context.moveTo(startX + 7.5 * opts.pix, startY + 0.5 * lineHeight - 5 * opts.pix);
          context.lineTo(startX + 2.5 * opts.pix, startY + 0.5 * lineHeight + 5 * opts.pix);
          context.lineTo(startX + 12.5 * opts.pix, startY + 0.5 * lineHeight + 5 * opts.pix);
          context.lineTo(startX + 7.5 * opts.pix, startY + 0.5 * lineHeight - 5 * opts.pix);
          break;
        case "diamond":
          context.moveTo(startX + 7.5 * opts.pix, startY + 0.5 * lineHeight - 5 * opts.pix);
          context.lineTo(startX + 2.5 * opts.pix, startY + 0.5 * lineHeight);
          context.lineTo(startX + 7.5 * opts.pix, startY + 0.5 * lineHeight + 5 * opts.pix);
          context.lineTo(startX + 12.5 * opts.pix, startY + 0.5 * lineHeight);
          context.lineTo(startX + 7.5 * opts.pix, startY + 0.5 * lineHeight - 5 * opts.pix);
          break;
        case "circle":
          context.moveTo(startX + 7.5 * opts.pix, startY + 0.5 * lineHeight);
          context.arc(startX + 7.5 * opts.pix, startY + 0.5 * lineHeight, 5 * opts.pix, 0, 2 * Math.PI);
          break;
        case "rect":
          context.moveTo(startX, startY + 0.5 * lineHeight - 5 * opts.pix);
          context.fillRect(startX, startY + 0.5 * lineHeight - 5 * opts.pix, 15 * opts.pix, 10 * opts.pix);
          break;
        case "square":
          context.moveTo(startX + 5 * opts.pix, startY + 0.5 * lineHeight - 5 * opts.pix);
          context.fillRect(startX + 5 * opts.pix, startY + 0.5 * lineHeight - 5 * opts.pix, 10 * opts.pix, 10 * opts.pix);
          break;
        case "none":
          break;
        default:
          context.moveTo(startX, startY + 0.5 * lineHeight - 5 * opts.pix);
          context.fillRect(startX, startY + 0.5 * lineHeight - 5 * opts.pix, 15 * opts.pix, 10 * opts.pix);
      }
      context.closePath();
      context.fill();
      context.stroke();
      startX += shapeWidth + shapeRight;
      let fontTrans = 0.5 * lineHeight + 0.5 * fontSize - 2;
      const legendText = item.legendText ? item.legendText : item.name;
      context.beginPath();
      context.setFontSize(fontSize);
      context.setFillStyle(item.show ? opts.legend.fontColor : opts.legend.hiddenColor);
      context.fillText(legendText, startX, startY + fontTrans);
      context.closePath();
      context.stroke();
      if (opts.legend.position == "top" || opts.legend.position == "bottom") {
        startX += measureText(legendText, fontSize, context) + itemGap;
        item.area[2] = startX;
      } else {
        item.area[2] = startX + measureText(legendText, fontSize, context) + itemGap;
        startX -= shapeWidth + shapeRight;
        startY += lineHeight;
      }
    }
  });
}
function drawPieDataPoints(series, opts, config2, context) {
  var process = arguments.length > 4 && arguments[4] !== void 0 ? arguments[4] : 1;
  var pieOption = assign({}, {
    activeOpacity: 0.5,
    activeRadius: 10,
    offsetAngle: 0,
    labelWidth: 15,
    ringWidth: 30,
    customRadius: 0,
    border: false,
    borderWidth: 2,
    borderColor: "#FFFFFF",
    centerColor: "#FFFFFF",
    linearType: "none",
    customColor: []
  }, opts.type == "pie" ? opts.extra.pie : opts.extra.ring);
  var centerPosition = {
    x: opts.area[3] + (opts.width - opts.area[1] - opts.area[3]) / 2,
    y: opts.area[0] + (opts.height - opts.area[0] - opts.area[2]) / 2
  };
  if (config2.pieChartLinePadding == 0) {
    config2.pieChartLinePadding = pieOption.activeRadius * opts.pix;
  }
  var radius = Math.min((opts.width - opts.area[1] - opts.area[3]) / 2 - config2.pieChartLinePadding - config2.pieChartTextPadding - config2._pieTextMaxLength_, (opts.height - opts.area[0] - opts.area[2]) / 2 - config2.pieChartLinePadding - config2.pieChartTextPadding);
  radius = radius < 10 ? 10 : radius;
  if (pieOption.customRadius > 0) {
    radius = pieOption.customRadius * opts.pix;
  }
  series = getPieDataPoints(series, radius, process);
  var activeRadius = pieOption.activeRadius * opts.pix;
  pieOption.customColor = fillCustomColor(pieOption.linearType, pieOption.customColor, series, config2);
  series = series.map(function(eachSeries) {
    eachSeries._start_ += pieOption.offsetAngle * Math.PI / 180;
    return eachSeries;
  });
  series.forEach(function(eachSeries, seriesIndex) {
    if (opts.tooltip) {
      if (opts.tooltip.index == seriesIndex) {
        context.beginPath();
        context.setFillStyle(hexToRgb(eachSeries.color, pieOption.activeOpacity || 0.5));
        context.moveTo(centerPosition.x, centerPosition.y);
        context.arc(centerPosition.x, centerPosition.y, eachSeries._radius_ + activeRadius, eachSeries._start_, eachSeries._start_ + 2 * eachSeries._proportion_ * Math.PI);
        context.closePath();
        context.fill();
      }
    }
    context.beginPath();
    context.setLineWidth(pieOption.borderWidth * opts.pix);
    context.lineJoin = "round";
    context.setStrokeStyle(pieOption.borderColor);
    var fillcolor = eachSeries.color;
    if (pieOption.linearType == "custom") {
      var grd;
      if (context.createCircularGradient) {
        grd = context.createCircularGradient(centerPosition.x, centerPosition.y, eachSeries._radius_);
      } else {
        grd = context.createRadialGradient(centerPosition.x, centerPosition.y, 0, centerPosition.x, centerPosition.y, eachSeries._radius_);
      }
      grd.addColorStop(0, hexToRgb(pieOption.customColor[eachSeries.linearIndex], 1));
      grd.addColorStop(1, hexToRgb(eachSeries.color, 1));
      fillcolor = grd;
    }
    context.setFillStyle(fillcolor);
    context.moveTo(centerPosition.x, centerPosition.y);
    context.arc(centerPosition.x, centerPosition.y, eachSeries._radius_, eachSeries._start_, eachSeries._start_ + 2 * eachSeries._proportion_ * Math.PI);
    context.closePath();
    context.fill();
    if (pieOption.border == true) {
      context.stroke();
    }
  });
  if (opts.type === "ring") {
    var innerPieWidth = radius * 0.6;
    if (typeof pieOption.ringWidth === "number" && pieOption.ringWidth > 0) {
      innerPieWidth = Math.max(0, radius - pieOption.ringWidth * opts.pix);
    }
    context.beginPath();
    context.setFillStyle(pieOption.centerColor);
    context.moveTo(centerPosition.x, centerPosition.y);
    context.arc(centerPosition.x, centerPosition.y, innerPieWidth, 0, 2 * Math.PI);
    context.closePath();
    context.fill();
  }
  if (opts.dataLabel !== false && process === 1) {
    drawPieText(series, opts, config2, context, radius, centerPosition);
  }
  if (process === 1 && opts.type === "ring") {
    drawRingTitle(opts, config2, context, centerPosition);
  }
  return {
    center: centerPosition,
    radius,
    series
  };
}
function drawRoseDataPoints(series, opts, config2, context) {
  var process = arguments.length > 4 && arguments[4] !== void 0 ? arguments[4] : 1;
  var roseOption = assign({}, {
    type: "area",
    activeOpacity: 0.5,
    activeRadius: 10,
    offsetAngle: 0,
    labelWidth: 15,
    border: false,
    borderWidth: 2,
    borderColor: "#FFFFFF",
    linearType: "none",
    customColor: []
  }, opts.extra.rose);
  if (config2.pieChartLinePadding == 0) {
    config2.pieChartLinePadding = roseOption.activeRadius * opts.pix;
  }
  var centerPosition = {
    x: opts.area[3] + (opts.width - opts.area[1] - opts.area[3]) / 2,
    y: opts.area[0] + (opts.height - opts.area[0] - opts.area[2]) / 2
  };
  var radius = Math.min((opts.width - opts.area[1] - opts.area[3]) / 2 - config2.pieChartLinePadding - config2.pieChartTextPadding - config2._pieTextMaxLength_, (opts.height - opts.area[0] - opts.area[2]) / 2 - config2.pieChartLinePadding - config2.pieChartTextPadding);
  radius = radius < 10 ? 10 : radius;
  var minRadius = roseOption.minRadius || radius * 0.5;
  series = getRoseDataPoints(series, roseOption.type, minRadius, radius, process);
  var activeRadius = roseOption.activeRadius * opts.pix;
  roseOption.customColor = fillCustomColor(roseOption.linearType, roseOption.customColor, series, config2);
  series = series.map(function(eachSeries) {
    eachSeries._start_ += (roseOption.offsetAngle || 0) * Math.PI / 180;
    return eachSeries;
  });
  series.forEach(function(eachSeries, seriesIndex) {
    if (opts.tooltip) {
      if (opts.tooltip.index == seriesIndex) {
        context.beginPath();
        context.setFillStyle(hexToRgb(eachSeries.color, roseOption.activeOpacity || 0.5));
        context.moveTo(centerPosition.x, centerPosition.y);
        context.arc(centerPosition.x, centerPosition.y, activeRadius + eachSeries._radius_, eachSeries._start_, eachSeries._start_ + 2 * eachSeries._rose_proportion_ * Math.PI);
        context.closePath();
        context.fill();
      }
    }
    context.beginPath();
    context.setLineWidth(roseOption.borderWidth * opts.pix);
    context.lineJoin = "round";
    context.setStrokeStyle(roseOption.borderColor);
    var fillcolor = eachSeries.color;
    if (roseOption.linearType == "custom") {
      var grd;
      if (context.createCircularGradient) {
        grd = context.createCircularGradient(centerPosition.x, centerPosition.y, eachSeries._radius_);
      } else {
        grd = context.createRadialGradient(centerPosition.x, centerPosition.y, 0, centerPosition.x, centerPosition.y, eachSeries._radius_);
      }
      grd.addColorStop(0, hexToRgb(roseOption.customColor[eachSeries.linearIndex], 1));
      grd.addColorStop(1, hexToRgb(eachSeries.color, 1));
      fillcolor = grd;
    }
    context.setFillStyle(fillcolor);
    context.moveTo(centerPosition.x, centerPosition.y);
    context.arc(centerPosition.x, centerPosition.y, eachSeries._radius_, eachSeries._start_, eachSeries._start_ + 2 * eachSeries._rose_proportion_ * Math.PI);
    context.closePath();
    context.fill();
    if (roseOption.border == true) {
      context.stroke();
    }
  });
  if (opts.dataLabel !== false && process === 1) {
    drawPieText(series, opts, config2, context, radius, centerPosition);
  }
  return {
    center: centerPosition,
    radius,
    series
  };
}
function drawArcbarDataPoints(series, opts, config2, context) {
  var process = arguments.length > 4 && arguments[4] !== void 0 ? arguments[4] : 1;
  var arcbarOption = assign({}, {
    startAngle: 0.75,
    endAngle: 0.25,
    type: "default",
    lineCap: "round",
    width: 12,
    gap: 2,
    linearType: "none",
    customColor: []
  }, opts.extra.arcbar);
  series = getArcbarDataPoints(series, arcbarOption, process);
  var centerPosition;
  if (arcbarOption.centerX || arcbarOption.centerY) {
    centerPosition = {
      x: arcbarOption.centerX ? arcbarOption.centerX : opts.width / 2,
      y: arcbarOption.centerY ? arcbarOption.centerY : opts.height / 2
    };
  } else {
    centerPosition = {
      x: opts.width / 2,
      y: opts.height / 2
    };
  }
  var radius;
  if (arcbarOption.radius) {
    radius = arcbarOption.radius;
  } else {
    radius = Math.min(centerPosition.x, centerPosition.y);
    radius -= 5 * opts.pix;
    radius -= arcbarOption.width / 2;
  }
  radius = radius < 10 ? 10 : radius;
  arcbarOption.customColor = fillCustomColor(arcbarOption.linearType, arcbarOption.customColor, series, config2);
  for (let i2 = 0; i2 < series.length; i2++) {
    let eachSeries = series[i2];
    context.setLineWidth(arcbarOption.width * opts.pix);
    context.setStrokeStyle(arcbarOption.backgroundColor || "#E9E9E9");
    context.setLineCap(arcbarOption.lineCap);
    context.beginPath();
    if (arcbarOption.type == "default") {
      context.arc(centerPosition.x, centerPosition.y, radius - (arcbarOption.width * opts.pix + arcbarOption.gap * opts.pix) * i2, arcbarOption.startAngle * Math.PI, arcbarOption.endAngle * Math.PI, false);
    } else {
      context.arc(centerPosition.x, centerPosition.y, radius - (arcbarOption.width * opts.pix + arcbarOption.gap * opts.pix) * i2, 0, 2 * Math.PI, false);
    }
    context.stroke();
    var fillColor = eachSeries.color;
    if (arcbarOption.linearType == "custom") {
      var grd = context.createLinearGradient(centerPosition.x - radius, centerPosition.y, centerPosition.x + radius, centerPosition.y);
      grd.addColorStop(1, hexToRgb(arcbarOption.customColor[eachSeries.linearIndex], 1));
      grd.addColorStop(0, hexToRgb(eachSeries.color, 1));
      fillColor = grd;
    }
    context.setLineWidth(arcbarOption.width * opts.pix);
    context.setStrokeStyle(fillColor);
    context.setLineCap(arcbarOption.lineCap);
    context.beginPath();
    context.arc(centerPosition.x, centerPosition.y, radius - (arcbarOption.width * opts.pix + arcbarOption.gap * opts.pix) * i2, arcbarOption.startAngle * Math.PI, eachSeries._proportion_ * Math.PI, false);
    context.stroke();
  }
  drawRingTitle(opts, config2, context, centerPosition);
  return {
    center: centerPosition,
    radius,
    series
  };
}
function drawGaugeDataPoints(categories, series, opts, config2, context) {
  var process = arguments.length > 5 && arguments[5] !== void 0 ? arguments[5] : 1;
  var gaugeOption = assign({}, {
    type: "default",
    startAngle: 0.75,
    endAngle: 0.25,
    width: 15,
    labelOffset: 13,
    splitLine: {
      fixRadius: 0,
      splitNumber: 10,
      width: 15,
      color: "#FFFFFF",
      childNumber: 5,
      childWidth: 5
    },
    pointer: {
      width: 15,
      color: "auto"
    }
  }, opts.extra.gauge);
  if (gaugeOption.oldAngle == void 0) {
    gaugeOption.oldAngle = gaugeOption.startAngle;
  }
  if (gaugeOption.oldData == void 0) {
    gaugeOption.oldData = 0;
  }
  categories = getGaugeAxisPoints(categories, gaugeOption.startAngle, gaugeOption.endAngle);
  var centerPosition = {
    x: opts.width / 2,
    y: opts.height / 2
  };
  var radius = Math.min(centerPosition.x, centerPosition.y);
  radius -= 5 * opts.pix;
  radius -= gaugeOption.width / 2;
  radius = radius < 10 ? 10 : radius;
  var innerRadius = radius - gaugeOption.width;
  var totalAngle = 0;
  if (gaugeOption.type == "progress") {
    var pieRadius = radius - gaugeOption.width * 3;
    context.beginPath();
    let gradient = context.createLinearGradient(centerPosition.x, centerPosition.y - pieRadius, centerPosition.x, centerPosition.y + pieRadius);
    gradient.addColorStop("0", hexToRgb(series[0].color, 0.3));
    gradient.addColorStop("1.0", hexToRgb("#FFFFFF", 0.1));
    context.setFillStyle(gradient);
    context.arc(centerPosition.x, centerPosition.y, pieRadius, 0, 2 * Math.PI, false);
    context.fill();
    context.setLineWidth(gaugeOption.width);
    context.setStrokeStyle(hexToRgb(series[0].color, 0.3));
    context.setLineCap("round");
    context.beginPath();
    context.arc(centerPosition.x, centerPosition.y, innerRadius, gaugeOption.startAngle * Math.PI, gaugeOption.endAngle * Math.PI, false);
    context.stroke();
    totalAngle = gaugeOption.startAngle - gaugeOption.endAngle + 1;
    totalAngle / gaugeOption.splitLine.splitNumber;
    let childAngle = totalAngle / gaugeOption.splitLine.splitNumber / gaugeOption.splitLine.childNumber;
    let startX = -radius - gaugeOption.width * 0.5 - gaugeOption.splitLine.fixRadius;
    let endX = -radius - gaugeOption.width - gaugeOption.splitLine.fixRadius + gaugeOption.splitLine.width;
    context.save();
    context.translate(centerPosition.x, centerPosition.y);
    context.rotate((gaugeOption.startAngle - 1) * Math.PI);
    let len = gaugeOption.splitLine.splitNumber * gaugeOption.splitLine.childNumber + 1;
    let proc = series[0].data * process;
    for (let i2 = 0; i2 < len; i2++) {
      context.beginPath();
      if (proc > i2 / len) {
        context.setStrokeStyle(hexToRgb(series[0].color, 1));
      } else {
        context.setStrokeStyle(hexToRgb(series[0].color, 0.3));
      }
      context.setLineWidth(3 * opts.pix);
      context.moveTo(startX, 0);
      context.lineTo(endX, 0);
      context.stroke();
      context.rotate(childAngle * Math.PI);
    }
    context.restore();
    series = getGaugeArcbarDataPoints(series, gaugeOption, process);
    context.setLineWidth(gaugeOption.width);
    context.setStrokeStyle(series[0].color);
    context.setLineCap("round");
    context.beginPath();
    context.arc(centerPosition.x, centerPosition.y, innerRadius, gaugeOption.startAngle * Math.PI, series[0]._proportion_ * Math.PI, false);
    context.stroke();
    let pointerRadius = radius - gaugeOption.width * 2.5;
    context.save();
    context.translate(centerPosition.x, centerPosition.y);
    context.rotate((series[0]._proportion_ - 1) * Math.PI);
    context.beginPath();
    context.setLineWidth(gaugeOption.width / 3);
    let gradient3 = context.createLinearGradient(0, -pointerRadius * 0.6, 0, pointerRadius * 0.6);
    gradient3.addColorStop("0", hexToRgb("#FFFFFF", 0));
    gradient3.addColorStop("0.5", hexToRgb(series[0].color, 1));
    gradient3.addColorStop("1.0", hexToRgb("#FFFFFF", 0));
    context.setStrokeStyle(gradient3);
    context.arc(0, 0, pointerRadius, 0.85 * Math.PI, 1.15 * Math.PI, false);
    context.stroke();
    context.beginPath();
    context.setLineWidth(1);
    context.setStrokeStyle(series[0].color);
    context.setFillStyle(series[0].color);
    context.moveTo(-pointerRadius - gaugeOption.width / 3 / 2, -4);
    context.lineTo(-pointerRadius - gaugeOption.width / 3 / 2 - 4, 0);
    context.lineTo(-pointerRadius - gaugeOption.width / 3 / 2, 4);
    context.lineTo(-pointerRadius - gaugeOption.width / 3 / 2, -4);
    context.stroke();
    context.fill();
    context.restore();
  } else {
    context.setLineWidth(gaugeOption.width);
    context.setLineCap("butt");
    for (let i2 = 0; i2 < categories.length; i2++) {
      let eachCategories = categories[i2];
      context.beginPath();
      context.setStrokeStyle(eachCategories.color);
      context.arc(centerPosition.x, centerPosition.y, radius, eachCategories._startAngle_ * Math.PI, eachCategories._endAngle_ * Math.PI, false);
      context.stroke();
    }
    context.save();
    totalAngle = gaugeOption.startAngle - gaugeOption.endAngle + 1;
    let splitAngle = totalAngle / gaugeOption.splitLine.splitNumber;
    let childAngle = totalAngle / gaugeOption.splitLine.splitNumber / gaugeOption.splitLine.childNumber;
    let startX = -radius - gaugeOption.width * 0.5 - gaugeOption.splitLine.fixRadius;
    let endX = -radius - gaugeOption.width * 0.5 - gaugeOption.splitLine.fixRadius + gaugeOption.splitLine.width;
    let childendX = -radius - gaugeOption.width * 0.5 - gaugeOption.splitLine.fixRadius + gaugeOption.splitLine.childWidth;
    context.translate(centerPosition.x, centerPosition.y);
    context.rotate((gaugeOption.startAngle - 1) * Math.PI);
    for (let i2 = 0; i2 < gaugeOption.splitLine.splitNumber + 1; i2++) {
      context.beginPath();
      context.setStrokeStyle(gaugeOption.splitLine.color);
      context.setLineWidth(2 * opts.pix);
      context.moveTo(startX, 0);
      context.lineTo(endX, 0);
      context.stroke();
      context.rotate(splitAngle * Math.PI);
    }
    context.restore();
    context.save();
    context.translate(centerPosition.x, centerPosition.y);
    context.rotate((gaugeOption.startAngle - 1) * Math.PI);
    for (let i2 = 0; i2 < gaugeOption.splitLine.splitNumber * gaugeOption.splitLine.childNumber + 1; i2++) {
      context.beginPath();
      context.setStrokeStyle(gaugeOption.splitLine.color);
      context.setLineWidth(1 * opts.pix);
      context.moveTo(startX, 0);
      context.lineTo(childendX, 0);
      context.stroke();
      context.rotate(childAngle * Math.PI);
    }
    context.restore();
    series = getGaugeDataPoints(series, categories, gaugeOption, process);
    for (let i2 = 0; i2 < series.length; i2++) {
      let eachSeries = series[i2];
      context.save();
      context.translate(centerPosition.x, centerPosition.y);
      context.rotate((eachSeries._proportion_ - 1) * Math.PI);
      context.beginPath();
      context.setFillStyle(eachSeries.color);
      context.moveTo(gaugeOption.pointer.width, 0);
      context.lineTo(0, -gaugeOption.pointer.width / 2);
      context.lineTo(-innerRadius, 0);
      context.lineTo(0, gaugeOption.pointer.width / 2);
      context.lineTo(gaugeOption.pointer.width, 0);
      context.closePath();
      context.fill();
      context.beginPath();
      context.setFillStyle("#FFFFFF");
      context.arc(0, 0, gaugeOption.pointer.width / 6, 0, 2 * Math.PI, false);
      context.fill();
      context.restore();
    }
    if (opts.dataLabel !== false) {
      drawGaugeLabel(gaugeOption, radius, centerPosition, opts, config2, context);
    }
  }
  drawRingTitle(opts, config2, context, centerPosition);
  if (process === 1 && opts.type === "gauge") {
    opts.extra.gauge.oldAngle = series[0]._proportion_;
    opts.extra.gauge.oldData = series[0].data;
  }
  return {
    center: centerPosition,
    radius,
    innerRadius,
    categories,
    totalAngle
  };
}
function drawRadarDataPoints(series, opts, config2, context) {
  var process = arguments.length > 4 && arguments[4] !== void 0 ? arguments[4] : 1;
  var radarOption = assign({}, {
    gridColor: "#cccccc",
    gridType: "radar",
    gridEval: 1,
    axisLabel: false,
    axisLabelTofix: 0,
    labelColor: "#666666",
    labelPointShow: false,
    labelPointRadius: 3,
    labelPointColor: "#cccccc",
    opacity: 0.2,
    gridCount: 3,
    border: false,
    borderWidth: 2,
    linearType: "none",
    customColor: []
  }, opts.extra.radar);
  var coordinateAngle = getRadarCoordinateSeries(opts.categories.length);
  var centerPosition = {
    x: opts.area[3] + (opts.width - opts.area[1] - opts.area[3]) / 2,
    y: opts.area[0] + (opts.height - opts.area[0] - opts.area[2]) / 2
  };
  var xr = (opts.width - opts.area[1] - opts.area[3]) / 2;
  var yr = (opts.height - opts.area[0] - opts.area[2]) / 2;
  var radius = Math.min(xr - (getMaxTextListLength(opts.categories, config2.fontSize, context) + config2.radarLabelTextMargin), yr - config2.radarLabelTextMargin);
  radius -= config2.radarLabelTextMargin * opts.pix;
  radius = radius < 10 ? 10 : radius;
  context.beginPath();
  context.setLineWidth(1 * opts.pix);
  context.setStrokeStyle(radarOption.gridColor);
  coordinateAngle.forEach(function(angle, index) {
    var pos = convertCoordinateOrigin(radius * Math.cos(angle), radius * Math.sin(angle), centerPosition);
    context.moveTo(centerPosition.x, centerPosition.y);
    if (index % radarOption.gridEval == 0) {
      context.lineTo(pos.x, pos.y);
    }
  });
  context.stroke();
  context.closePath();
  var _loop = function _loop2(i3) {
    var startPos = {};
    context.beginPath();
    context.setLineWidth(1 * opts.pix);
    context.setStrokeStyle(radarOption.gridColor);
    if (radarOption.gridType == "radar") {
      coordinateAngle.forEach(function(angle, index) {
        var pos2 = convertCoordinateOrigin(radius / radarOption.gridCount * i3 * Math.cos(angle), radius / radarOption.gridCount * i3 * Math.sin(angle), centerPosition);
        if (index === 0) {
          startPos = pos2;
          context.moveTo(pos2.x, pos2.y);
        } else {
          context.lineTo(pos2.x, pos2.y);
        }
      });
      context.lineTo(startPos.x, startPos.y);
    } else {
      var pos = convertCoordinateOrigin(radius / radarOption.gridCount * i3 * Math.cos(1.5), radius / radarOption.gridCount * i3 * Math.sin(1.5), centerPosition);
      context.arc(centerPosition.x, centerPosition.y, centerPosition.y - pos.y, 0, 2 * Math.PI, false);
    }
    context.stroke();
    context.closePath();
  };
  for (var i2 = 1; i2 <= radarOption.gridCount; i2++) {
    _loop(i2);
  }
  radarOption.customColor = fillCustomColor(radarOption.linearType, radarOption.customColor, series, config2);
  var radarDataPoints = getRadarDataPoints(coordinateAngle, centerPosition, radius, series, opts, process);
  radarDataPoints.forEach(function(eachSeries, seriesIndex) {
    context.beginPath();
    context.setLineWidth(radarOption.borderWidth * opts.pix);
    context.setStrokeStyle(eachSeries.color);
    var fillcolor = hexToRgb(eachSeries.color, radarOption.opacity);
    if (radarOption.linearType == "custom") {
      var grd;
      if (context.createCircularGradient) {
        grd = context.createCircularGradient(centerPosition.x, centerPosition.y, radius);
      } else {
        grd = context.createRadialGradient(centerPosition.x, centerPosition.y, 0, centerPosition.x, centerPosition.y, radius);
      }
      grd.addColorStop(0, hexToRgb(radarOption.customColor[series[seriesIndex].linearIndex], radarOption.opacity));
      grd.addColorStop(1, hexToRgb(eachSeries.color, radarOption.opacity));
      fillcolor = grd;
    }
    context.setFillStyle(fillcolor);
    eachSeries.data.forEach(function(item, index) {
      if (index === 0) {
        context.moveTo(item.position.x, item.position.y);
      } else {
        context.lineTo(item.position.x, item.position.y);
      }
    });
    context.closePath();
    context.fill();
    if (radarOption.border === true) {
      context.stroke();
    }
    context.closePath();
    if (opts.dataPointShape !== false) {
      var points = eachSeries.data.map(function(item) {
        return item.position;
      });
      drawPointShape(points, eachSeries.color, eachSeries.pointShape, context, opts);
    }
  });
  if (radarOption.axisLabel === true) {
    const maxData = Math.max(radarOption.max, Math.max.apply(null, dataCombine(series)));
    const stepLength = radius / radarOption.gridCount;
    const fontSize = opts.fontSize * opts.pix;
    context.setFontSize(fontSize);
    context.setFillStyle(opts.fontColor);
    context.setTextAlign("left");
    for (var i2 = 0; i2 < radarOption.gridCount + 1; i2++) {
      let label = i2 * maxData / radarOption.gridCount;
      label = label.toFixed(radarOption.axisLabelTofix);
      context.fillText(String(label), centerPosition.x + 3 * opts.pix, centerPosition.y - i2 * stepLength + fontSize / 2);
    }
  }
  drawRadarLabel(coordinateAngle, radius, centerPosition, opts, config2, context);
  if (opts.dataLabel !== false && process === 1) {
    radarDataPoints.forEach(function(eachSeries, seriesIndex) {
      context.beginPath();
      var fontSize = eachSeries.textSize * opts.pix || config2.fontSize;
      context.setFontSize(fontSize);
      context.setFillStyle(eachSeries.textColor || opts.fontColor);
      eachSeries.data.forEach(function(item, index) {
        if (Math.abs(item.position.x - centerPosition.x) < 2) {
          if (item.position.y < centerPosition.y) {
            context.setTextAlign("center");
            context.fillText(item.value, item.position.x, item.position.y - 4);
          } else {
            context.setTextAlign("center");
            context.fillText(item.value, item.position.x, item.position.y + fontSize + 2);
          }
        } else {
          if (item.position.x < centerPosition.x) {
            context.setTextAlign("right");
            context.fillText(item.value, item.position.x - 4, item.position.y + fontSize / 2 - 2);
          } else {
            context.setTextAlign("left");
            context.fillText(item.value, item.position.x + 4, item.position.y + fontSize / 2 - 2);
          }
        }
      });
      context.closePath();
      context.stroke();
    });
    context.setTextAlign("left");
  }
  return {
    center: centerPosition,
    radius,
    angleList: coordinateAngle
  };
}
function lonlat2mercator(longitude, latitude) {
  var mercator = Array(2);
  var x2 = longitude * 2003750834e-2 / 180;
  var y2 = Math.log(Math.tan((90 + latitude) * Math.PI / 360)) / (Math.PI / 180);
  y2 = y2 * 2003750834e-2 / 180;
  mercator[0] = x2;
  mercator[1] = y2;
  return mercator;
}
function getBoundingBox(data) {
  var bounds = {}, coords;
  bounds.xMin = 180;
  bounds.xMax = 0;
  bounds.yMin = 90;
  bounds.yMax = 0;
  for (var i2 = 0; i2 < data.length; i2++) {
    var coorda = data[i2].geometry.coordinates;
    for (var k2 = 0; k2 < coorda.length; k2++) {
      coords = coorda[k2];
      if (coords.length == 1) {
        coords = coords[0];
      }
      for (var j2 = 0; j2 < coords.length; j2++) {
        var longitude = coords[j2][0];
        var latitude = coords[j2][1];
        var point = {
          x: longitude,
          y: latitude
        };
        bounds.xMin = bounds.xMin < point.x ? bounds.xMin : point.x;
        bounds.xMax = bounds.xMax > point.x ? bounds.xMax : point.x;
        bounds.yMin = bounds.yMin < point.y ? bounds.yMin : point.y;
        bounds.yMax = bounds.yMax > point.y ? bounds.yMax : point.y;
      }
    }
  }
  return bounds;
}
function coordinateToPoint(latitude, longitude, bounds, scale, xoffset, yoffset) {
  return {
    x: (longitude - bounds.xMin) * scale + xoffset,
    y: (bounds.yMax - latitude) * scale + yoffset
  };
}
function pointToCoordinate(pointY, pointX, bounds, scale, xoffset, yoffset) {
  return {
    x: (pointX - xoffset) / scale + bounds.xMin,
    y: bounds.yMax - (pointY - yoffset) / scale
  };
}
function isRayIntersectsSegment(poi, s_poi, e_poi) {
  if (s_poi[1] == e_poi[1]) {
    return false;
  }
  if (s_poi[1] > poi[1] && e_poi[1] > poi[1]) {
    return false;
  }
  if (s_poi[1] < poi[1] && e_poi[1] < poi[1]) {
    return false;
  }
  if (s_poi[1] == poi[1] && e_poi[1] > poi[1]) {
    return false;
  }
  if (e_poi[1] == poi[1] && s_poi[1] > poi[1]) {
    return false;
  }
  if (s_poi[0] < poi[0] && e_poi[1] < poi[1]) {
    return false;
  }
  let xseg = e_poi[0] - (e_poi[0] - s_poi[0]) * (e_poi[1] - poi[1]) / (e_poi[1] - s_poi[1]);
  if (xseg < poi[0]) {
    return false;
  } else {
    return true;
  }
}
function isPoiWithinPoly(poi, poly, mercator) {
  let sinsc = 0;
  for (let i2 = 0; i2 < poly.length; i2++) {
    let epoly = poly[i2][0];
    if (poly.length == 1) {
      epoly = poly[i2][0];
    }
    for (let j2 = 0; j2 < epoly.length - 1; j2++) {
      let s_poi = epoly[j2];
      let e_poi = epoly[j2 + 1];
      if (mercator) {
        s_poi = lonlat2mercator(epoly[j2][0], epoly[j2][1]);
        e_poi = lonlat2mercator(epoly[j2 + 1][0], epoly[j2 + 1][1]);
      }
      if (isRayIntersectsSegment(poi, s_poi, e_poi)) {
        sinsc += 1;
      }
    }
  }
  if (sinsc % 2 == 1) {
    return true;
  } else {
    return false;
  }
}
function drawMapDataPoints(series, opts, config2, context) {
  var mapOption = assign({}, {
    border: true,
    mercator: false,
    borderWidth: 1,
    borderColor: "#666666",
    fillOpacity: 0.6,
    activeBorderColor: "#f04864",
    activeFillColor: "#facc14",
    activeFillOpacity: 1
  }, opts.extra.map);
  var coords, point;
  var data = series;
  var bounds = getBoundingBox(data);
  if (mapOption.mercator) {
    var max = lonlat2mercator(bounds.xMax, bounds.yMax);
    var min = lonlat2mercator(bounds.xMin, bounds.yMin);
    bounds.xMax = max[0];
    bounds.yMax = max[1];
    bounds.xMin = min[0];
    bounds.yMin = min[1];
  }
  var xScale = opts.width / Math.abs(bounds.xMax - bounds.xMin);
  var yScale = opts.height / Math.abs(bounds.yMax - bounds.yMin);
  var scale = xScale < yScale ? xScale : yScale;
  var xoffset = opts.width / 2 - Math.abs(bounds.xMax - bounds.xMin) / 2 * scale;
  var yoffset = opts.height / 2 - Math.abs(bounds.yMax - bounds.yMin) / 2 * scale;
  for (var i2 = 0; i2 < data.length; i2++) {
    context.beginPath();
    context.setLineWidth(mapOption.borderWidth * opts.pix);
    context.setStrokeStyle(mapOption.borderColor);
    context.setFillStyle(hexToRgb(series[i2].color, mapOption.fillOpacity));
    if (opts.tooltip) {
      if (opts.tooltip.index == i2) {
        context.setStrokeStyle(mapOption.activeBorderColor);
        context.setFillStyle(hexToRgb(mapOption.activeFillColor, mapOption.activeFillOpacity));
      }
    }
    var coorda = data[i2].geometry.coordinates;
    for (var k2 = 0; k2 < coorda.length; k2++) {
      coords = coorda[k2];
      if (coords.length == 1) {
        coords = coords[0];
      }
      for (var j2 = 0; j2 < coords.length; j2++) {
        var gaosi = Array(2);
        if (mapOption.mercator) {
          gaosi = lonlat2mercator(coords[j2][0], coords[j2][1]);
        } else {
          gaosi = coords[j2];
        }
        point = coordinateToPoint(gaosi[1], gaosi[0], bounds, scale, xoffset, yoffset);
        if (j2 === 0) {
          context.beginPath();
          context.moveTo(point.x, point.y);
        } else {
          context.lineTo(point.x, point.y);
        }
      }
      context.fill();
      if (mapOption.border == true) {
        context.stroke();
      }
    }
  }
  if (opts.dataLabel == true) {
    for (var i2 = 0; i2 < data.length; i2++) {
      var centerPoint = data[i2].properties.centroid;
      if (centerPoint) {
        if (mapOption.mercator) {
          centerPoint = lonlat2mercator(data[i2].properties.centroid[0], data[i2].properties.centroid[1]);
        }
        point = coordinateToPoint(centerPoint[1], centerPoint[0], bounds, scale, xoffset, yoffset);
        let fontSize = data[i2].textSize * opts.pix || config2.fontSize;
        let text = data[i2].properties.name;
        context.beginPath();
        context.setFontSize(fontSize);
        context.setFillStyle(data[i2].textColor || opts.fontColor);
        context.fillText(text, point.x - measureText(text, fontSize, context) / 2, point.y + fontSize / 2);
        context.closePath();
        context.stroke();
      }
    }
  }
  opts.chartData.mapData = {
    bounds,
    scale,
    xoffset,
    yoffset,
    mercator: mapOption.mercator
  };
  drawToolTipBridge(opts, config2, context, 1);
  context.draw();
}
function normalInt(min, max, iter) {
  iter = iter == 0 ? 1 : iter;
  var arr = [];
  for (var i2 = 0; i2 < iter; i2++) {
    arr[i2] = Math.random();
  }
  return Math.floor(arr.reduce(function(i3, j2) {
    return i3 + j2;
  }) / iter * (max - min)) + min;
}
function collisionNew(area, points, width, height) {
  var isIn = false;
  for (let i2 = 0; i2 < points.length; i2++) {
    if (points[i2].area) {
      if (area[3] < points[i2].area[1] || area[0] > points[i2].area[2] || area[1] > points[i2].area[3] || area[2] < points[i2].area[0]) {
        if (area[0] < 0 || area[1] < 0 || area[2] > width || area[3] > height) {
          isIn = true;
          break;
        } else {
          isIn = false;
        }
      } else {
        isIn = true;
        break;
      }
    }
  }
  return isIn;
}
function getWordCloudPoint(opts, type, context) {
  let points = opts.series;
  switch (type) {
    case "normal":
      for (let i2 = 0; i2 < points.length; i2++) {
        let text = points[i2].name;
        let tHeight = points[i2].textSize * opts.pix;
        let tWidth = measureText(text, tHeight, context);
        let x2, y2;
        let area;
        let breaknum = 0;
        while (true) {
          breaknum++;
          x2 = normalInt(-opts.width / 2, opts.width / 2, 5) - tWidth / 2;
          y2 = normalInt(-opts.height / 2, opts.height / 2, 5) + tHeight / 2;
          area = [
            x2 - 5 + opts.width / 2,
            y2 - 5 - tHeight + opts.height / 2,
            x2 + tWidth + 5 + opts.width / 2,
            y2 + 5 + opts.height / 2
          ];
          let isCollision2 = collisionNew(area, points, opts.width, opts.height);
          if (!isCollision2)
            break;
          if (breaknum == 1e3) {
            area = [-100, -100, -100, -100];
            break;
          }
        }
        points[i2].area = area;
      }
      break;
    case "vertical":
      let Spin = function() {
        if (Math.random() > 0.7) {
          return true;
        } else {
          return false;
        }
      };
      for (let i2 = 0; i2 < points.length; i2++) {
        let text = points[i2].name;
        let tHeight = points[i2].textSize * opts.pix;
        let tWidth = measureText(text, tHeight, context);
        let isSpin = Spin();
        let x2, y2, area, areav;
        let breaknum = 0;
        while (true) {
          breaknum++;
          let isCollision2;
          if (isSpin) {
            x2 = normalInt(-opts.width / 2, opts.width / 2, 5) - tWidth / 2;
            y2 = normalInt(-opts.height / 2, opts.height / 2, 5) + tHeight / 2;
            area = [y2 - 5 - tWidth + opts.width / 2, -x2 - 5 + opts.height / 2, y2 + 5 + opts.width / 2, -x2 + tHeight + 5 + opts.height / 2];
            areav = [opts.width - (opts.width / 2 - opts.height / 2) - (-x2 + tHeight + 5 + opts.height / 2) - 5, opts.height / 2 - opts.width / 2 + (y2 - 5 - tWidth + opts.width / 2) - 5, opts.width - (opts.width / 2 - opts.height / 2) - (-x2 + tHeight + 5 + opts.height / 2) + tHeight, opts.height / 2 - opts.width / 2 + (y2 - 5 - tWidth + opts.width / 2) + tWidth + 5];
            isCollision2 = collisionNew(areav, points, opts.height, opts.width);
          } else {
            x2 = normalInt(-opts.width / 2, opts.width / 2, 5) - tWidth / 2;
            y2 = normalInt(-opts.height / 2, opts.height / 2, 5) + tHeight / 2;
            area = [x2 - 5 + opts.width / 2, y2 - 5 - tHeight + opts.height / 2, x2 + tWidth + 5 + opts.width / 2, y2 + 5 + opts.height / 2];
            isCollision2 = collisionNew(area, points, opts.width, opts.height);
          }
          if (!isCollision2)
            break;
          if (breaknum == 1e3) {
            area = [-1e3, -1e3, -1e3, -1e3];
            break;
          }
        }
        if (isSpin) {
          points[i2].area = areav;
          points[i2].areav = area;
        } else {
          points[i2].area = area;
        }
        points[i2].rotate = isSpin;
      }
      break;
  }
  return points;
}
function drawWordCloudDataPoints(series, opts, config2, context) {
  let process = arguments.length > 4 && arguments[4] !== void 0 ? arguments[4] : 1;
  let wordOption = assign({}, {
    type: "normal",
    autoColors: true
  }, opts.extra.word);
  if (!opts.chartData.wordCloudData) {
    opts.chartData.wordCloudData = getWordCloudPoint(opts, wordOption.type, context);
  }
  context.beginPath();
  context.setFillStyle(opts.background);
  context.rect(0, 0, opts.width, opts.height);
  context.fill();
  context.save();
  let points = opts.chartData.wordCloudData;
  context.translate(opts.width / 2, opts.height / 2);
  for (let i2 = 0; i2 < points.length; i2++) {
    context.save();
    if (points[i2].rotate) {
      context.rotate(90 * Math.PI / 180);
    }
    let text = points[i2].name;
    let tHeight = points[i2].textSize * opts.pix;
    let tWidth = measureText(text, tHeight, context);
    context.beginPath();
    context.setStrokeStyle(points[i2].color);
    context.setFillStyle(points[i2].color);
    context.setFontSize(tHeight);
    if (points[i2].rotate) {
      if (points[i2].areav[0] > 0) {
        if (opts.tooltip) {
          if (opts.tooltip.index == i2) {
            context.strokeText(text, (points[i2].areav[0] + 5 - opts.width / 2) * process - tWidth * (1 - process) / 2, (points[i2].areav[1] + 5 + tHeight - opts.height / 2) * process);
          } else {
            context.fillText(text, (points[i2].areav[0] + 5 - opts.width / 2) * process - tWidth * (1 - process) / 2, (points[i2].areav[1] + 5 + tHeight - opts.height / 2) * process);
          }
        } else {
          context.fillText(text, (points[i2].areav[0] + 5 - opts.width / 2) * process - tWidth * (1 - process) / 2, (points[i2].areav[1] + 5 + tHeight - opts.height / 2) * process);
        }
      }
    } else {
      if (points[i2].area[0] > 0) {
        if (opts.tooltip) {
          if (opts.tooltip.index == i2) {
            context.strokeText(text, (points[i2].area[0] + 5 - opts.width / 2) * process - tWidth * (1 - process) / 2, (points[i2].area[1] + 5 + tHeight - opts.height / 2) * process);
          } else {
            context.fillText(text, (points[i2].area[0] + 5 - opts.width / 2) * process - tWidth * (1 - process) / 2, (points[i2].area[1] + 5 + tHeight - opts.height / 2) * process);
          }
        } else {
          context.fillText(text, (points[i2].area[0] + 5 - opts.width / 2) * process - tWidth * (1 - process) / 2, (points[i2].area[1] + 5 + tHeight - opts.height / 2) * process);
        }
      }
    }
    context.stroke();
    context.restore();
  }
  context.restore();
}
function drawFunnelDataPoints(series, opts, config2, context) {
  let process = arguments.length > 4 && arguments[4] !== void 0 ? arguments[4] : 1;
  let funnelOption = assign({}, {
    type: "funnel",
    activeWidth: 10,
    activeOpacity: 0.3,
    border: false,
    borderWidth: 2,
    borderColor: "#FFFFFF",
    fillOpacity: 1,
    labelAlign: "right",
    linearType: "none",
    customColor: []
  }, opts.extra.funnel);
  let eachSpacing = (opts.height - opts.area[0] - opts.area[2]) / series.length;
  let centerPosition = {
    x: opts.area[3] + (opts.width - opts.area[1] - opts.area[3]) / 2,
    y: opts.height - opts.area[2]
  };
  let activeWidth = funnelOption.activeWidth * opts.pix;
  let radius = Math.min((opts.width - opts.area[1] - opts.area[3]) / 2 - activeWidth, (opts.height - opts.area[0] - opts.area[2]) / 2 - activeWidth);
  series = getFunnelDataPoints(series, radius, funnelOption.type, eachSpacing, process);
  context.save();
  context.translate(centerPosition.x, centerPosition.y);
  funnelOption.customColor = fillCustomColor(funnelOption.linearType, funnelOption.customColor, series, config2);
  if (funnelOption.type == "pyramid") {
    for (let i2 = 0; i2 < series.length; i2++) {
      if (i2 == series.length - 1) {
        if (opts.tooltip) {
          if (opts.tooltip.index == i2) {
            context.beginPath();
            context.setFillStyle(hexToRgb(series[i2].color, funnelOption.activeOpacity));
            context.moveTo(-activeWidth, -eachSpacing);
            context.lineTo(-series[i2].radius - activeWidth, 0);
            context.lineTo(series[i2].radius + activeWidth, 0);
            context.lineTo(activeWidth, -eachSpacing);
            context.lineTo(-activeWidth, -eachSpacing);
            context.closePath();
            context.fill();
          }
        }
        series[i2].funnelArea = [centerPosition.x - series[i2].radius, centerPosition.y - eachSpacing * (i2 + 1), centerPosition.x + series[i2].radius, centerPosition.y - eachSpacing * i2];
        context.beginPath();
        context.setLineWidth(funnelOption.borderWidth * opts.pix);
        context.setStrokeStyle(funnelOption.borderColor);
        var fillColor = hexToRgb(series[i2].color, funnelOption.fillOpacity);
        if (funnelOption.linearType == "custom") {
          var grd = context.createLinearGradient(series[i2].radius, -eachSpacing, -series[i2].radius, -eachSpacing);
          grd.addColorStop(0, hexToRgb(series[i2].color, funnelOption.fillOpacity));
          grd.addColorStop(0.5, hexToRgb(funnelOption.customColor[series[i2].linearIndex], funnelOption.fillOpacity));
          grd.addColorStop(1, hexToRgb(series[i2].color, funnelOption.fillOpacity));
          fillColor = grd;
        }
        context.setFillStyle(fillColor);
        context.moveTo(0, -eachSpacing);
        context.lineTo(-series[i2].radius, 0);
        context.lineTo(series[i2].radius, 0);
        context.lineTo(0, -eachSpacing);
        context.closePath();
        context.fill();
        if (funnelOption.border == true) {
          context.stroke();
        }
      } else {
        if (opts.tooltip) {
          if (opts.tooltip.index == i2) {
            context.beginPath();
            context.setFillStyle(hexToRgb(series[i2].color, funnelOption.activeOpacity));
            context.moveTo(0, 0);
            context.lineTo(-series[i2].radius - activeWidth, 0);
            context.lineTo(-series[i2 + 1].radius - activeWidth, -eachSpacing);
            context.lineTo(series[i2 + 1].radius + activeWidth, -eachSpacing);
            context.lineTo(series[i2].radius + activeWidth, 0);
            context.lineTo(0, 0);
            context.closePath();
            context.fill();
          }
        }
        series[i2].funnelArea = [centerPosition.x - series[i2].radius, centerPosition.y - eachSpacing * (i2 + 1), centerPosition.x + series[i2].radius, centerPosition.y - eachSpacing * i2];
        context.beginPath();
        context.setLineWidth(funnelOption.borderWidth * opts.pix);
        context.setStrokeStyle(funnelOption.borderColor);
        var fillColor = hexToRgb(series[i2].color, funnelOption.fillOpacity);
        if (funnelOption.linearType == "custom") {
          var grd = context.createLinearGradient(series[i2].radius, -eachSpacing, -series[i2].radius, -eachSpacing);
          grd.addColorStop(0, hexToRgb(series[i2].color, funnelOption.fillOpacity));
          grd.addColorStop(0.5, hexToRgb(funnelOption.customColor[series[i2].linearIndex], funnelOption.fillOpacity));
          grd.addColorStop(1, hexToRgb(series[i2].color, funnelOption.fillOpacity));
          fillColor = grd;
        }
        context.setFillStyle(fillColor);
        context.moveTo(0, 0);
        context.lineTo(-series[i2].radius, 0);
        context.lineTo(-series[i2 + 1].radius, -eachSpacing);
        context.lineTo(series[i2 + 1].radius, -eachSpacing);
        context.lineTo(series[i2].radius, 0);
        context.lineTo(0, 0);
        context.closePath();
        context.fill();
        if (funnelOption.border == true) {
          context.stroke();
        }
      }
      context.translate(0, -eachSpacing);
    }
  } else {
    for (let i2 = 0; i2 < series.length; i2++) {
      if (i2 == 0) {
        if (opts.tooltip) {
          if (opts.tooltip.index == i2) {
            context.beginPath();
            context.setFillStyle(hexToRgb(series[i2].color, funnelOption.activeOpacity));
            context.moveTo(-activeWidth, 0);
            context.lineTo(-series[i2].radius - activeWidth, -eachSpacing);
            context.lineTo(series[i2].radius + activeWidth, -eachSpacing);
            context.lineTo(activeWidth, 0);
            context.lineTo(-activeWidth, 0);
            context.closePath();
            context.fill();
          }
        }
        series[i2].funnelArea = [centerPosition.x - series[i2].radius, centerPosition.y - eachSpacing, centerPosition.x + series[i2].radius, centerPosition.y];
        context.beginPath();
        context.setLineWidth(funnelOption.borderWidth * opts.pix);
        context.setStrokeStyle(funnelOption.borderColor);
        var fillColor = hexToRgb(series[i2].color, funnelOption.fillOpacity);
        if (funnelOption.linearType == "custom") {
          var grd = context.createLinearGradient(series[i2].radius, -eachSpacing, -series[i2].radius, -eachSpacing);
          grd.addColorStop(0, hexToRgb(series[i2].color, funnelOption.fillOpacity));
          grd.addColorStop(0.5, hexToRgb(funnelOption.customColor[series[i2].linearIndex], funnelOption.fillOpacity));
          grd.addColorStop(1, hexToRgb(series[i2].color, funnelOption.fillOpacity));
          fillColor = grd;
        }
        context.setFillStyle(fillColor);
        context.moveTo(0, 0);
        context.lineTo(-series[i2].radius, -eachSpacing);
        context.lineTo(series[i2].radius, -eachSpacing);
        context.lineTo(0, 0);
        context.closePath();
        context.fill();
        if (funnelOption.border == true) {
          context.stroke();
        }
      } else {
        if (opts.tooltip) {
          if (opts.tooltip.index == i2) {
            context.beginPath();
            context.setFillStyle(hexToRgb(series[i2].color, funnelOption.activeOpacity));
            context.moveTo(0, 0);
            context.lineTo(-series[i2 - 1].radius - activeWidth, 0);
            context.lineTo(-series[i2].radius - activeWidth, -eachSpacing);
            context.lineTo(series[i2].radius + activeWidth, -eachSpacing);
            context.lineTo(series[i2 - 1].radius + activeWidth, 0);
            context.lineTo(0, 0);
            context.closePath();
            context.fill();
          }
        }
        series[i2].funnelArea = [centerPosition.x - series[i2].radius, centerPosition.y - eachSpacing * (i2 + 1), centerPosition.x + series[i2].radius, centerPosition.y - eachSpacing * i2];
        context.beginPath();
        context.setLineWidth(funnelOption.borderWidth * opts.pix);
        context.setStrokeStyle(funnelOption.borderColor);
        var fillColor = hexToRgb(series[i2].color, funnelOption.fillOpacity);
        if (funnelOption.linearType == "custom") {
          var grd = context.createLinearGradient(series[i2].radius, -eachSpacing, -series[i2].radius, -eachSpacing);
          grd.addColorStop(0, hexToRgb(series[i2].color, funnelOption.fillOpacity));
          grd.addColorStop(0.5, hexToRgb(funnelOption.customColor[series[i2].linearIndex], funnelOption.fillOpacity));
          grd.addColorStop(1, hexToRgb(series[i2].color, funnelOption.fillOpacity));
          fillColor = grd;
        }
        context.setFillStyle(fillColor);
        context.moveTo(0, 0);
        context.lineTo(-series[i2 - 1].radius, 0);
        context.lineTo(-series[i2].radius, -eachSpacing);
        context.lineTo(series[i2].radius, -eachSpacing);
        context.lineTo(series[i2 - 1].radius, 0);
        context.lineTo(0, 0);
        context.closePath();
        context.fill();
        if (funnelOption.border == true) {
          context.stroke();
        }
      }
      context.translate(0, -eachSpacing);
    }
  }
  context.restore();
  if (opts.dataLabel !== false && process === 1) {
    drawFunnelText(series, opts, context, eachSpacing, funnelOption.labelAlign, activeWidth, centerPosition);
  }
  return {
    center: centerPosition,
    radius,
    series
  };
}
function drawFunnelText(series, opts, context, eachSpacing, labelAlign, activeWidth, centerPosition) {
  for (let i2 = 0; i2 < series.length; i2++) {
    let item = series[i2];
    if (item.labelShow === false) {
      continue;
    }
    let startX, endX, startY, fontSize;
    let text = item.formatter ? item.formatter(item, i2, series, opts) : util.toFixed(item._proportion_ * 100) + "%";
    text = item.labelText ? item.labelText : text;
    if (labelAlign == "right") {
      if (opts.extra.funnel.type === "pyramid") {
        if (i2 == series.length - 1) {
          startX = (item.funnelArea[2] + centerPosition.x) / 2;
        } else {
          startX = (item.funnelArea[2] + series[i2 + 1].funnelArea[2]) / 2;
        }
      } else {
        if (i2 == 0) {
          startX = (item.funnelArea[2] + centerPosition.x) / 2;
        } else {
          startX = (item.funnelArea[2] + series[i2 - 1].funnelArea[2]) / 2;
        }
      }
      endX = startX + activeWidth * 2;
      startY = item.funnelArea[1] + eachSpacing / 2;
      fontSize = item.textSize * opts.pix || opts.fontSize * opts.pix;
      context.setLineWidth(1 * opts.pix);
      context.setStrokeStyle(item.color);
      context.setFillStyle(item.color);
      context.beginPath();
      context.moveTo(startX, startY);
      context.lineTo(endX, startY);
      context.stroke();
      context.closePath();
      context.beginPath();
      context.moveTo(endX, startY);
      context.arc(endX, startY, 2 * opts.pix, 0, 2 * Math.PI);
      context.closePath();
      context.fill();
      context.beginPath();
      context.setFontSize(fontSize);
      context.setFillStyle(item.textColor || opts.fontColor);
      context.fillText(text, endX + 5, startY + fontSize / 2 - 2);
      context.closePath();
      context.stroke();
      context.closePath();
    } else {
      if (opts.extra.funnel.type === "pyramid") {
        if (i2 == series.length - 1) {
          startX = (item.funnelArea[0] + centerPosition.x) / 2;
        } else {
          startX = (item.funnelArea[0] + series[i2 + 1].funnelArea[0]) / 2;
        }
      } else {
        if (i2 == 0) {
          startX = (item.funnelArea[0] + centerPosition.x) / 2;
        } else {
          startX = (item.funnelArea[0] + series[i2 - 1].funnelArea[0]) / 2;
        }
      }
      endX = startX - activeWidth * 2;
      startY = item.funnelArea[1] + eachSpacing / 2;
      fontSize = item.textSize * opts.pix || opts.fontSize * opts.pix;
      context.setLineWidth(1 * opts.pix);
      context.setStrokeStyle(item.color);
      context.setFillStyle(item.color);
      context.beginPath();
      context.moveTo(startX, startY);
      context.lineTo(endX, startY);
      context.stroke();
      context.closePath();
      context.beginPath();
      context.moveTo(endX, startY);
      context.arc(endX, startY, 2, 0, 2 * Math.PI);
      context.closePath();
      context.fill();
      context.beginPath();
      context.setFontSize(fontSize);
      context.setFillStyle(item.textColor || opts.fontColor);
      context.fillText(text, endX - 5 - measureText(text, fontSize, context), startY + fontSize / 2 - 2);
      context.closePath();
      context.stroke();
      context.closePath();
    }
  }
}
function drawCanvas(opts, context) {
  context.draw();
}
var Timing = {
  easeIn: function easeIn(pos) {
    return Math.pow(pos, 3);
  },
  easeOut: function easeOut(pos) {
    return Math.pow(pos - 1, 3) + 1;
  },
  easeInOut: function easeInOut(pos) {
    if ((pos /= 0.5) < 1) {
      return 0.5 * Math.pow(pos, 3);
    } else {
      return 0.5 * (Math.pow(pos - 2, 3) + 2);
    }
  },
  linear: function linear(pos) {
    return pos;
  }
};
function Animation(opts) {
  this.isStop = false;
  opts.duration = typeof opts.duration === "undefined" ? 1e3 : opts.duration;
  opts.timing = opts.timing || "easeInOut";
  var delay = 17;
  function createAnimationFrame() {
    if (typeof setTimeout !== "undefined") {
      return function(step, delay2) {
        setTimeout(function() {
          var timeStamp = +/* @__PURE__ */ new Date();
          step(timeStamp);
        }, delay2);
      };
    } else if (typeof requestAnimationFrame !== "undefined") {
      return requestAnimationFrame;
    } else {
      return function(step) {
        step(null);
      };
    }
  }
  var animationFrame = createAnimationFrame();
  var startTimeStamp = null;
  var _step = function step(timestamp) {
    if (timestamp === null || this.isStop === true) {
      opts.onProcess && opts.onProcess(1);
      opts.onAnimationFinish && opts.onAnimationFinish();
      return;
    }
    if (startTimeStamp === null) {
      startTimeStamp = timestamp;
    }
    if (timestamp - startTimeStamp < opts.duration) {
      var process = (timestamp - startTimeStamp) / opts.duration;
      var timingFunction = Timing[opts.timing];
      process = timingFunction(process);
      opts.onProcess && opts.onProcess(process);
      animationFrame(_step, delay);
    } else {
      opts.onProcess && opts.onProcess(1);
      opts.onAnimationFinish && opts.onAnimationFinish();
    }
  };
  _step = _step.bind(this);
  animationFrame(_step, delay);
}
Animation.prototype.stop = function() {
  this.isStop = true;
};
function drawCharts(type, opts, config2, context) {
  var _this = this;
  var series = opts.series;
  if (type === "pie" || type === "ring" || type === "mount" || type === "rose" || type === "funnel") {
    series = fixPieSeries(series, opts);
  }
  var categories = opts.categories;
  if (type === "mount") {
    categories = [];
    for (let j2 = 0; j2 < series.length; j2++) {
      if (series[j2].show !== false)
        categories.push(series[j2].name);
    }
    opts.categories = categories;
  }
  series = fillSeries(series, opts, config2);
  var duration = opts.animation ? opts.duration : 0;
  _this.animationInstance && _this.animationInstance.stop();
  var seriesMA = null;
  if (type == "candle") {
    let average = assign({}, opts.extra.candle.average);
    if (average.show) {
      seriesMA = calCandleMA(average.day, average.name, average.color, series[0].data);
      seriesMA = fillSeries(seriesMA, opts, config2);
      opts.seriesMA = seriesMA;
    } else if (opts.seriesMA) {
      seriesMA = opts.seriesMA = fillSeries(opts.seriesMA, opts, config2);
    } else {
      seriesMA = series;
    }
  } else {
    seriesMA = series;
  }
  opts._series_ = series = filterSeries(series);
  opts.area = new Array(4);
  for (let j2 = 0; j2 < 4; j2++) {
    opts.area[j2] = opts.padding[j2] * opts.pix;
  }
  var _calLegendData = calLegendData(seriesMA, opts, config2, opts.chartData, context), legendHeight = _calLegendData.area.wholeHeight, legendWidth = _calLegendData.area.wholeWidth;
  switch (opts.legend.position) {
    case "top":
      opts.area[0] += legendHeight;
      break;
    case "bottom":
      opts.area[2] += legendHeight;
      break;
    case "left":
      opts.area[3] += legendWidth;
      break;
    case "right":
      opts.area[1] += legendWidth;
      break;
  }
  let _calYAxisData = {}, yAxisWidth = 0;
  if (opts.type === "line" || opts.type === "column" || opts.type === "mount" || opts.type === "area" || opts.type === "mix" || opts.type === "candle" || opts.type === "scatter" || opts.type === "bubble" || opts.type === "bar") {
    _calYAxisData = calYAxisData(series, opts, config2, context);
    yAxisWidth = _calYAxisData.yAxisWidth;
    if (opts.yAxis.showTitle) {
      let maxTitleHeight = 0;
      for (let i2 = 0; i2 < opts.yAxis.data.length; i2++) {
        maxTitleHeight = Math.max(maxTitleHeight, opts.yAxis.data[i2].titleFontSize ? opts.yAxis.data[i2].titleFontSize * opts.pix : config2.fontSize);
      }
      opts.area[0] += maxTitleHeight;
    }
    let rightIndex = 0, leftIndex = 0;
    for (let i2 = 0; i2 < yAxisWidth.length; i2++) {
      if (yAxisWidth[i2].position == "left") {
        if (leftIndex > 0) {
          opts.area[3] += yAxisWidth[i2].width + opts.yAxis.padding * opts.pix;
        } else {
          opts.area[3] += yAxisWidth[i2].width;
        }
        leftIndex += 1;
      } else if (yAxisWidth[i2].position == "right") {
        if (rightIndex > 0) {
          opts.area[1] += yAxisWidth[i2].width + opts.yAxis.padding * opts.pix;
        } else {
          opts.area[1] += yAxisWidth[i2].width;
        }
        rightIndex += 1;
      }
    }
  } else {
    config2.yAxisWidth = yAxisWidth;
  }
  opts.chartData.yAxisData = _calYAxisData;
  if (opts.categories && opts.categories.length && opts.type !== "radar" && opts.type !== "gauge" && opts.type !== "bar") {
    opts.chartData.xAxisData = getXAxisPoints(opts.categories, opts);
    let _calCategoriesData = calCategoriesData(opts.categories, opts, config2, opts.chartData.xAxisData.eachSpacing, context), xAxisHeight = _calCategoriesData.xAxisHeight, angle = _calCategoriesData.angle;
    config2.xAxisHeight = xAxisHeight;
    config2._xAxisTextAngle_ = angle;
    opts.area[2] += xAxisHeight;
    opts.chartData.categoriesData = _calCategoriesData;
  } else {
    if (opts.type === "line" || opts.type === "area" || opts.type === "scatter" || opts.type === "bubble" || opts.type === "bar") {
      opts.chartData.xAxisData = calXAxisData(series, opts, config2, context);
      categories = opts.chartData.xAxisData.rangesFormat;
      let _calCategoriesData = calCategoriesData(categories, opts, config2, opts.chartData.xAxisData.eachSpacing, context), xAxisHeight = _calCategoriesData.xAxisHeight, angle = _calCategoriesData.angle;
      config2.xAxisHeight = xAxisHeight;
      config2._xAxisTextAngle_ = angle;
      opts.area[2] += xAxisHeight;
      opts.chartData.categoriesData = _calCategoriesData;
    } else {
      opts.chartData.xAxisData = {
        xAxisPoints: []
      };
    }
  }
  if (opts.enableScroll && opts.xAxis.scrollAlign == "right" && opts._scrollDistance_ === void 0) {
    let offsetLeft = 0, xAxisPoints = opts.chartData.xAxisData.xAxisPoints, startX = opts.chartData.xAxisData.startX, endX = opts.chartData.xAxisData.endX, eachSpacing = opts.chartData.xAxisData.eachSpacing;
    let totalWidth = eachSpacing * (xAxisPoints.length - 1);
    let screenWidth = endX - startX;
    offsetLeft = screenWidth - totalWidth;
    _this.scrollOption.currentOffset = offsetLeft;
    _this.scrollOption.startTouchX = offsetLeft;
    _this.scrollOption.distance = 0;
    _this.scrollOption.lastMoveTime = 0;
    opts._scrollDistance_ = offsetLeft;
  }
  if (type === "pie" || type === "ring" || type === "rose") {
    config2._pieTextMaxLength_ = opts.dataLabel === false ? 0 : getPieTextMaxLength(seriesMA, config2, context, opts);
  }
  switch (type) {
    case "word":
      this.animationInstance = new Animation({
        timing: opts.timing,
        duration,
        onProcess: function(process) {
          context.clearRect(0, 0, opts.width, opts.height);
          if (opts.rotate) {
            contextRotate(context, opts);
          }
          drawWordCloudDataPoints(series, opts, config2, context, process);
          drawCanvas(opts, context);
        },
        onAnimationFinish: function onAnimationFinish() {
          _this.uevent.trigger("renderComplete");
        }
      });
      break;
    case "map":
      context.clearRect(0, 0, opts.width, opts.height);
      drawMapDataPoints(series, opts, config2, context);
      break;
    case "funnel":
      this.animationInstance = new Animation({
        timing: opts.timing,
        duration,
        onProcess: function(process) {
          context.clearRect(0, 0, opts.width, opts.height);
          if (opts.rotate) {
            contextRotate(context, opts);
          }
          opts.chartData.funnelData = drawFunnelDataPoints(series, opts, config2, context, process);
          drawLegend(opts.series, opts, config2, context, opts.chartData);
          drawToolTipBridge(opts, config2, context, process);
          drawCanvas(opts, context);
        },
        onAnimationFinish: function onAnimationFinish() {
          _this.uevent.trigger("renderComplete");
        }
      });
      break;
    case "line":
      this.animationInstance = new Animation({
        timing: opts.timing,
        duration,
        onProcess: function onProcess(process) {
          context.clearRect(0, 0, opts.width, opts.height);
          if (opts.rotate) {
            contextRotate(context, opts);
          }
          drawYAxisGrid(categories, opts, config2, context);
          drawXAxis(categories, opts, config2, context);
          var _drawLineDataPoints = drawLineDataPoints(series, opts, config2, context, process), xAxisPoints = _drawLineDataPoints.xAxisPoints, calPoints = _drawLineDataPoints.calPoints, eachSpacing = _drawLineDataPoints.eachSpacing;
          opts.chartData.xAxisPoints = xAxisPoints;
          opts.chartData.calPoints = calPoints;
          opts.chartData.eachSpacing = eachSpacing;
          drawYAxis(series, opts, config2, context);
          if (opts.enableMarkLine !== false && process === 1) {
            drawMarkLine(opts, config2, context);
          }
          drawLegend(opts.series, opts, config2, context, opts.chartData);
          drawToolTipBridge(opts, config2, context, process);
          drawCanvas(opts, context);
        },
        onAnimationFinish: function onAnimationFinish() {
          _this.uevent.trigger("renderComplete");
        }
      });
      break;
    case "scatter":
      this.animationInstance = new Animation({
        timing: opts.timing,
        duration,
        onProcess: function onProcess(process) {
          context.clearRect(0, 0, opts.width, opts.height);
          if (opts.rotate) {
            contextRotate(context, opts);
          }
          drawYAxisGrid(categories, opts, config2, context);
          drawXAxis(categories, opts, config2, context);
          var _drawScatterDataPoints = drawScatterDataPoints(series, opts, config2, context, process), xAxisPoints = _drawScatterDataPoints.xAxisPoints, calPoints = _drawScatterDataPoints.calPoints, eachSpacing = _drawScatterDataPoints.eachSpacing;
          opts.chartData.xAxisPoints = xAxisPoints;
          opts.chartData.calPoints = calPoints;
          opts.chartData.eachSpacing = eachSpacing;
          drawYAxis(series, opts, config2, context);
          if (opts.enableMarkLine !== false && process === 1) {
            drawMarkLine(opts, config2, context);
          }
          drawLegend(opts.series, opts, config2, context, opts.chartData);
          drawToolTipBridge(opts, config2, context, process);
          drawCanvas(opts, context);
        },
        onAnimationFinish: function onAnimationFinish() {
          _this.uevent.trigger("renderComplete");
        }
      });
      break;
    case "bubble":
      this.animationInstance = new Animation({
        timing: opts.timing,
        duration,
        onProcess: function onProcess(process) {
          context.clearRect(0, 0, opts.width, opts.height);
          if (opts.rotate) {
            contextRotate(context, opts);
          }
          drawYAxisGrid(categories, opts, config2, context);
          drawXAxis(categories, opts, config2, context);
          var _drawBubbleDataPoints = drawBubbleDataPoints(series, opts, config2, context, process), xAxisPoints = _drawBubbleDataPoints.xAxisPoints, calPoints = _drawBubbleDataPoints.calPoints, eachSpacing = _drawBubbleDataPoints.eachSpacing;
          opts.chartData.xAxisPoints = xAxisPoints;
          opts.chartData.calPoints = calPoints;
          opts.chartData.eachSpacing = eachSpacing;
          drawYAxis(series, opts, config2, context);
          if (opts.enableMarkLine !== false && process === 1) {
            drawMarkLine(opts, config2, context);
          }
          drawLegend(opts.series, opts, config2, context, opts.chartData);
          drawToolTipBridge(opts, config2, context, process);
          drawCanvas(opts, context);
        },
        onAnimationFinish: function onAnimationFinish() {
          _this.uevent.trigger("renderComplete");
        }
      });
      break;
    case "mix":
      this.animationInstance = new Animation({
        timing: opts.timing,
        duration,
        onProcess: function onProcess(process) {
          context.clearRect(0, 0, opts.width, opts.height);
          if (opts.rotate) {
            contextRotate(context, opts);
          }
          drawYAxisGrid(categories, opts, config2, context);
          drawXAxis(categories, opts, config2, context);
          var _drawMixDataPoints = drawMixDataPoints(series, opts, config2, context, process), xAxisPoints = _drawMixDataPoints.xAxisPoints, calPoints = _drawMixDataPoints.calPoints, eachSpacing = _drawMixDataPoints.eachSpacing;
          opts.chartData.xAxisPoints = xAxisPoints;
          opts.chartData.calPoints = calPoints;
          opts.chartData.eachSpacing = eachSpacing;
          drawYAxis(series, opts, config2, context);
          if (opts.enableMarkLine !== false && process === 1) {
            drawMarkLine(opts, config2, context);
          }
          drawLegend(opts.series, opts, config2, context, opts.chartData);
          drawToolTipBridge(opts, config2, context, process);
          drawCanvas(opts, context);
        },
        onAnimationFinish: function onAnimationFinish() {
          _this.uevent.trigger("renderComplete");
        }
      });
      break;
    case "column":
      this.animationInstance = new Animation({
        timing: opts.timing,
        duration,
        onProcess: function onProcess(process) {
          context.clearRect(0, 0, opts.width, opts.height);
          if (opts.rotate) {
            contextRotate(context, opts);
          }
          drawYAxisGrid(categories, opts, config2, context);
          drawXAxis(categories, opts, config2, context);
          var _drawColumnDataPoints = drawColumnDataPoints(series, opts, config2, context, process), xAxisPoints = _drawColumnDataPoints.xAxisPoints, calPoints = _drawColumnDataPoints.calPoints, eachSpacing = _drawColumnDataPoints.eachSpacing;
          opts.chartData.xAxisPoints = xAxisPoints;
          opts.chartData.calPoints = calPoints;
          opts.chartData.eachSpacing = eachSpacing;
          drawYAxis(series, opts, config2, context);
          if (opts.enableMarkLine !== false && process === 1) {
            drawMarkLine(opts, config2, context);
          }
          drawLegend(opts.series, opts, config2, context, opts.chartData);
          drawToolTipBridge(opts, config2, context, process);
          drawCanvas(opts, context);
        },
        onAnimationFinish: function onAnimationFinish() {
          _this.uevent.trigger("renderComplete");
        }
      });
      break;
    case "mount":
      this.animationInstance = new Animation({
        timing: opts.timing,
        duration,
        onProcess: function onProcess(process) {
          context.clearRect(0, 0, opts.width, opts.height);
          if (opts.rotate) {
            contextRotate(context, opts);
          }
          drawYAxisGrid(categories, opts, config2, context);
          drawXAxis(categories, opts, config2, context);
          var _drawMountDataPoints = drawMountDataPoints(series, opts, config2, context, process), xAxisPoints = _drawMountDataPoints.xAxisPoints, calPoints = _drawMountDataPoints.calPoints, eachSpacing = _drawMountDataPoints.eachSpacing;
          opts.chartData.xAxisPoints = xAxisPoints;
          opts.chartData.calPoints = calPoints;
          opts.chartData.eachSpacing = eachSpacing;
          drawYAxis(series, opts, config2, context);
          if (opts.enableMarkLine !== false && process === 1) {
            drawMarkLine(opts, config2, context);
          }
          drawLegend(opts.series, opts, config2, context, opts.chartData);
          drawToolTipBridge(opts, config2, context, process);
          drawCanvas(opts, context);
        },
        onAnimationFinish: function onAnimationFinish() {
          _this.uevent.trigger("renderComplete");
        }
      });
      break;
    case "bar":
      this.animationInstance = new Animation({
        timing: opts.timing,
        duration,
        onProcess: function onProcess(process) {
          context.clearRect(0, 0, opts.width, opts.height);
          if (opts.rotate) {
            contextRotate(context, opts);
          }
          drawXAxis(categories, opts, config2, context);
          var _drawBarDataPoints = drawBarDataPoints(series, opts, config2, context, process), yAxisPoints = _drawBarDataPoints.yAxisPoints, calPoints = _drawBarDataPoints.calPoints, eachSpacing = _drawBarDataPoints.eachSpacing;
          opts.chartData.yAxisPoints = yAxisPoints;
          opts.chartData.xAxisPoints = opts.chartData.xAxisData.xAxisPoints;
          opts.chartData.calPoints = calPoints;
          opts.chartData.eachSpacing = eachSpacing;
          drawYAxis(series, opts, config2, context);
          if (opts.enableMarkLine !== false && process === 1) {
            drawMarkLine(opts, config2, context);
          }
          drawLegend(opts.series, opts, config2, context, opts.chartData);
          drawToolTipBridge(opts, config2, context, process);
          drawCanvas(opts, context);
        },
        onAnimationFinish: function onAnimationFinish() {
          _this.uevent.trigger("renderComplete");
        }
      });
      break;
    case "area":
      this.animationInstance = new Animation({
        timing: opts.timing,
        duration,
        onProcess: function onProcess(process) {
          context.clearRect(0, 0, opts.width, opts.height);
          if (opts.rotate) {
            contextRotate(context, opts);
          }
          drawYAxisGrid(categories, opts, config2, context);
          drawXAxis(categories, opts, config2, context);
          var _drawAreaDataPoints = drawAreaDataPoints(series, opts, config2, context, process), xAxisPoints = _drawAreaDataPoints.xAxisPoints, calPoints = _drawAreaDataPoints.calPoints, eachSpacing = _drawAreaDataPoints.eachSpacing;
          opts.chartData.xAxisPoints = xAxisPoints;
          opts.chartData.calPoints = calPoints;
          opts.chartData.eachSpacing = eachSpacing;
          drawYAxis(series, opts, config2, context);
          if (opts.enableMarkLine !== false && process === 1) {
            drawMarkLine(opts, config2, context);
          }
          drawLegend(opts.series, opts, config2, context, opts.chartData);
          drawToolTipBridge(opts, config2, context, process);
          drawCanvas(opts, context);
        },
        onAnimationFinish: function onAnimationFinish() {
          _this.uevent.trigger("renderComplete");
        }
      });
      break;
    case "ring":
      this.animationInstance = new Animation({
        timing: opts.timing,
        duration,
        onProcess: function onProcess(process) {
          context.clearRect(0, 0, opts.width, opts.height);
          if (opts.rotate) {
            contextRotate(context, opts);
          }
          opts.chartData.pieData = drawPieDataPoints(series, opts, config2, context, process);
          drawLegend(opts.series, opts, config2, context, opts.chartData);
          drawToolTipBridge(opts, config2, context, process);
          drawCanvas(opts, context);
        },
        onAnimationFinish: function onAnimationFinish() {
          _this.uevent.trigger("renderComplete");
        }
      });
      break;
    case "pie":
      this.animationInstance = new Animation({
        timing: opts.timing,
        duration,
        onProcess: function onProcess(process) {
          context.clearRect(0, 0, opts.width, opts.height);
          if (opts.rotate) {
            contextRotate(context, opts);
          }
          opts.chartData.pieData = drawPieDataPoints(series, opts, config2, context, process);
          drawLegend(opts.series, opts, config2, context, opts.chartData);
          drawToolTipBridge(opts, config2, context, process);
          drawCanvas(opts, context);
        },
        onAnimationFinish: function onAnimationFinish() {
          _this.uevent.trigger("renderComplete");
        }
      });
      break;
    case "rose":
      this.animationInstance = new Animation({
        timing: opts.timing,
        duration,
        onProcess: function onProcess(process) {
          context.clearRect(0, 0, opts.width, opts.height);
          if (opts.rotate) {
            contextRotate(context, opts);
          }
          opts.chartData.pieData = drawRoseDataPoints(series, opts, config2, context, process);
          drawLegend(opts.series, opts, config2, context, opts.chartData);
          drawToolTipBridge(opts, config2, context, process);
          drawCanvas(opts, context);
        },
        onAnimationFinish: function onAnimationFinish() {
          _this.uevent.trigger("renderComplete");
        }
      });
      break;
    case "radar":
      this.animationInstance = new Animation({
        timing: opts.timing,
        duration,
        onProcess: function onProcess(process) {
          context.clearRect(0, 0, opts.width, opts.height);
          if (opts.rotate) {
            contextRotate(context, opts);
          }
          opts.chartData.radarData = drawRadarDataPoints(series, opts, config2, context, process);
          drawLegend(opts.series, opts, config2, context, opts.chartData);
          drawToolTipBridge(opts, config2, context, process);
          drawCanvas(opts, context);
        },
        onAnimationFinish: function onAnimationFinish() {
          _this.uevent.trigger("renderComplete");
        }
      });
      break;
    case "arcbar":
      this.animationInstance = new Animation({
        timing: opts.timing,
        duration,
        onProcess: function onProcess(process) {
          context.clearRect(0, 0, opts.width, opts.height);
          if (opts.rotate) {
            contextRotate(context, opts);
          }
          opts.chartData.arcbarData = drawArcbarDataPoints(series, opts, config2, context, process);
          drawCanvas(opts, context);
        },
        onAnimationFinish: function onAnimationFinish() {
          _this.uevent.trigger("renderComplete");
        }
      });
      break;
    case "gauge":
      this.animationInstance = new Animation({
        timing: opts.timing,
        duration,
        onProcess: function onProcess(process) {
          context.clearRect(0, 0, opts.width, opts.height);
          if (opts.rotate) {
            contextRotate(context, opts);
          }
          opts.chartData.gaugeData = drawGaugeDataPoints(categories, series, opts, config2, context, process);
          drawCanvas(opts, context);
        },
        onAnimationFinish: function onAnimationFinish() {
          _this.uevent.trigger("renderComplete");
        }
      });
      break;
    case "candle":
      this.animationInstance = new Animation({
        timing: opts.timing,
        duration,
        onProcess: function onProcess(process) {
          context.clearRect(0, 0, opts.width, opts.height);
          if (opts.rotate) {
            contextRotate(context, opts);
          }
          drawYAxisGrid(categories, opts, config2, context);
          drawXAxis(categories, opts, config2, context);
          var _drawCandleDataPoints = drawCandleDataPoints(series, seriesMA, opts, config2, context, process), xAxisPoints = _drawCandleDataPoints.xAxisPoints, calPoints = _drawCandleDataPoints.calPoints, eachSpacing = _drawCandleDataPoints.eachSpacing;
          opts.chartData.xAxisPoints = xAxisPoints;
          opts.chartData.calPoints = calPoints;
          opts.chartData.eachSpacing = eachSpacing;
          drawYAxis(series, opts, config2, context);
          if (opts.enableMarkLine !== false && process === 1) {
            drawMarkLine(opts, config2, context);
          }
          if (seriesMA) {
            drawLegend(seriesMA, opts, config2, context, opts.chartData);
          } else {
            drawLegend(opts.series, opts, config2, context, opts.chartData);
          }
          drawToolTipBridge(opts, config2, context, process);
          drawCanvas(opts, context);
        },
        onAnimationFinish: function onAnimationFinish() {
          _this.uevent.trigger("renderComplete");
        }
      });
      break;
  }
}
function uChartsEvent() {
  this.events = {};
}
uChartsEvent.prototype.addEventListener = function(type, listener) {
  this.events[type] = this.events[type] || [];
  this.events[type].push(listener);
};
uChartsEvent.prototype.delEventListener = function(type) {
  this.events[type] = [];
};
uChartsEvent.prototype.trigger = function() {
  for (var _len = arguments.length, args = Array(_len), _key = 0; _key < _len; _key++) {
    args[_key] = arguments[_key];
  }
  var type = args[0];
  var params = args.slice(1);
  if (!!this.events[type]) {
    this.events[type].forEach(function(listener) {
      try {
        listener.apply(null, params);
      } catch (e) {
      }
    });
  }
};
var uCharts = function uCharts2(opts) {
  opts.pix = opts.pixelRatio ? opts.pixelRatio : 1;
  opts.fontSize = opts.fontSize ? opts.fontSize : 13;
  opts.fontColor = opts.fontColor ? opts.fontColor : config.fontColor;
  if (opts.background == "" || opts.background == "none") {
    opts.background = "#FFFFFF";
  }
  opts.title = assign({}, opts.title);
  opts.subtitle = assign({}, opts.subtitle);
  opts.duration = opts.duration ? opts.duration : 1e3;
  opts.yAxis = assign({}, {
    data: [],
    showTitle: false,
    disabled: false,
    disableGrid: false,
    splitNumber: 5,
    gridType: "solid",
    dashLength: 4 * opts.pix,
    gridColor: "#cccccc",
    padding: 10,
    fontColor: "#666666"
  }, opts.yAxis);
  opts.xAxis = assign({}, {
    rotateLabel: false,
    rotateAngle: 45,
    disabled: false,
    disableGrid: false,
    splitNumber: 5,
    calibration: false,
    gridType: "solid",
    dashLength: 4,
    scrollAlign: "left",
    boundaryGap: "center",
    axisLine: true,
    axisLineColor: "#cccccc"
  }, opts.xAxis);
  opts.xAxis.scrollPosition = opts.xAxis.scrollAlign;
  opts.legend = assign({}, {
    show: true,
    position: "bottom",
    float: "center",
    backgroundColor: "rgba(0,0,0,0)",
    borderColor: "rgba(0,0,0,0)",
    borderWidth: 0,
    padding: 5,
    margin: 5,
    itemGap: 10,
    fontSize: opts.fontSize,
    lineHeight: opts.fontSize,
    fontColor: opts.fontColor,
    formatter: {},
    hiddenColor: "#CECECE"
  }, opts.legend);
  opts.extra = assign({}, opts.extra);
  opts.rotate = opts.rotate ? true : false;
  opts.animation = opts.animation ? true : false;
  opts.rotate = opts.rotate ? true : false;
  opts.canvas2d = opts.canvas2d ? true : false;
  let config$$1 = assign({}, config);
  config$$1.color = opts.color ? opts.color : config$$1.color;
  if (opts.type == "pie") {
    config$$1.pieChartLinePadding = opts.dataLabel === false ? 0 : opts.extra.pie.labelWidth * opts.pix || config$$1.pieChartLinePadding * opts.pix;
  }
  if (opts.type == "ring") {
    config$$1.pieChartLinePadding = opts.dataLabel === false ? 0 : opts.extra.ring.labelWidth * opts.pix || config$$1.pieChartLinePadding * opts.pix;
  }
  if (opts.type == "rose") {
    config$$1.pieChartLinePadding = opts.dataLabel === false ? 0 : opts.extra.rose.labelWidth * opts.pix || config$$1.pieChartLinePadding * opts.pix;
  }
  config$$1.pieChartTextPadding = opts.dataLabel === false ? 0 : config$$1.pieChartTextPadding * opts.pix;
  config$$1.rotate = opts.rotate;
  if (opts.rotate) {
    let tempWidth = opts.width;
    let tempHeight = opts.height;
    opts.width = tempHeight;
    opts.height = tempWidth;
  }
  opts.padding = opts.padding ? opts.padding : config$$1.padding;
  config$$1.yAxisWidth = config.yAxisWidth * opts.pix;
  config$$1.xAxisHeight = config.xAxisHeight * opts.pix;
  if (opts.enableScroll && opts.xAxis.scrollShow) {
    config$$1.xAxisHeight += 6 * opts.pix;
  }
  config$$1.fontSize = opts.fontSize * opts.pix;
  config$$1.titleFontSize = config.titleFontSize * opts.pix;
  config$$1.subtitleFontSize = config.subtitleFontSize * opts.pix;
  config$$1.toolTipPadding = config.toolTipPadding * opts.pix;
  config$$1.toolTipLineHeight = config.toolTipLineHeight * opts.pix;
  if (!opts.context) {
    throw new Error("[uCharts] 未获取到context！注意：v2.0版本后，需要自行获取canvas的绘图上下文并传入opts.context！");
  }
  this.context = opts.context;
  if (!this.context.setTextAlign) {
    this.context.setStrokeStyle = function(e) {
      return this.strokeStyle = e;
    };
    this.context.setLineWidth = function(e) {
      return this.lineWidth = e;
    };
    this.context.setLineCap = function(e) {
      return this.lineCap = e;
    };
    this.context.setFontSize = function(e) {
      return this.font = e + "px sans-serif";
    };
    this.context.setFillStyle = function(e) {
      return this.fillStyle = e;
    };
    this.context.setTextAlign = function(e) {
      return this.textAlign = e;
    };
    this.context.draw = function() {
    };
  }
  if (!this.context.setLineDash) {
    this.context.setLineDash = function(e) {
    };
  }
  opts.chartData = {};
  this.uevent = new uChartsEvent();
  this.scrollOption = {
    currentOffset: 0,
    startTouchX: 0,
    distance: 0,
    lastMoveTime: 0
  };
  this.opts = opts;
  this.config = config$$1;
  drawCharts.call(this, opts.type, opts, config$$1, this.context);
};
uCharts.prototype.updateData = function() {
  let data = arguments.length > 0 && arguments[0] !== void 0 ? arguments[0] : {};
  this.opts = assign({}, this.opts, data);
  this.opts.updateData = true;
  let scrollPosition = data.scrollPosition || "current";
  switch (scrollPosition) {
    case "current":
      this.opts._scrollDistance_ = this.scrollOption.currentOffset;
      break;
    case "left":
      this.opts._scrollDistance_ = 0;
      this.scrollOption = {
        currentOffset: 0,
        startTouchX: 0,
        distance: 0,
        lastMoveTime: 0
      };
      break;
    case "right":
      let _calYAxisData = calYAxisData(this.opts.series, this.opts, this.config, this.context), yAxisWidth = _calYAxisData.yAxisWidth;
      this.config.yAxisWidth = yAxisWidth;
      let offsetLeft = 0;
      let _getXAxisPoints0 = getXAxisPoints(this.opts.categories, this.opts, this.config), xAxisPoints = _getXAxisPoints0.xAxisPoints, startX = _getXAxisPoints0.startX, endX = _getXAxisPoints0.endX, eachSpacing = _getXAxisPoints0.eachSpacing;
      let totalWidth = eachSpacing * (xAxisPoints.length - 1);
      let screenWidth = endX - startX;
      offsetLeft = screenWidth - totalWidth;
      this.scrollOption = {
        currentOffset: offsetLeft,
        startTouchX: offsetLeft,
        distance: 0,
        lastMoveTime: 0
      };
      this.opts._scrollDistance_ = offsetLeft;
      break;
  }
  drawCharts.call(this, this.opts.type, this.opts, this.config, this.context);
};
uCharts.prototype.zoom = function() {
  var val = arguments.length > 0 && arguments[0] !== void 0 ? arguments[0] : this.opts.xAxis.itemCount;
  if (this.opts.enableScroll !== true) {
    console.log("[uCharts] 请启用滚动条后使用");
    return;
  }
  let centerPoint = Math.round(Math.abs(this.scrollOption.currentOffset) / this.opts.chartData.eachSpacing) + Math.round(this.opts.xAxis.itemCount / 2);
  this.opts.animation = false;
  this.opts.xAxis.itemCount = val.itemCount;
  let _calYAxisData = calYAxisData(this.opts.series, this.opts, this.config, this.context), yAxisWidth = _calYAxisData.yAxisWidth;
  this.config.yAxisWidth = yAxisWidth;
  let offsetLeft = 0;
  let _getXAxisPoints0 = getXAxisPoints(this.opts.categories, this.opts, this.config), xAxisPoints = _getXAxisPoints0.xAxisPoints, startX = _getXAxisPoints0.startX, endX = _getXAxisPoints0.endX, eachSpacing = _getXAxisPoints0.eachSpacing;
  let centerLeft = eachSpacing * centerPoint;
  let screenWidth = endX - startX;
  let MaxLeft = screenWidth - eachSpacing * (xAxisPoints.length - 1);
  offsetLeft = screenWidth / 2 - centerLeft;
  if (offsetLeft > 0) {
    offsetLeft = 0;
  }
  if (offsetLeft < MaxLeft) {
    offsetLeft = MaxLeft;
  }
  this.scrollOption = {
    currentOffset: offsetLeft,
    startTouchX: 0,
    distance: 0,
    lastMoveTime: 0
  };
  calValidDistance(this, offsetLeft, this.opts.chartData, this.config, this.opts);
  this.opts._scrollDistance_ = offsetLeft;
  drawCharts.call(this, this.opts.type, this.opts, this.config, this.context);
};
uCharts.prototype.dobuleZoom = function(e) {
  if (this.opts.enableScroll !== true) {
    console.log("[uCharts] 请启用滚动条后使用");
    return;
  }
  const tcs = e.changedTouches;
  if (tcs.length < 2) {
    return;
  }
  for (var i2 = 0; i2 < tcs.length; i2++) {
    tcs[i2].x = tcs[i2].x ? tcs[i2].x : tcs[i2].clientX;
    tcs[i2].y = tcs[i2].y ? tcs[i2].y : tcs[i2].clientY;
  }
  const ntcs = [getTouches(tcs[0], this.opts, e), getTouches(tcs[1], this.opts, e)];
  const xlength = Math.abs(ntcs[0].x - ntcs[1].x);
  if (!this.scrollOption.moveCount) {
    let cts0 = { changedTouches: [{ x: tcs[0].x, y: this.opts.area[0] / this.opts.pix + 2 }] };
    let cts1 = { changedTouches: [{ x: tcs[1].x, y: this.opts.area[0] / this.opts.pix + 2 }] };
    if (this.opts.rotate) {
      cts0 = { changedTouches: [{ x: this.opts.height / this.opts.pix - this.opts.area[0] / this.opts.pix - 2, y: tcs[0].y }] };
      cts1 = { changedTouches: [{ x: this.opts.height / this.opts.pix - this.opts.area[0] / this.opts.pix - 2, y: tcs[1].y }] };
    }
    const moveCurrent1 = this.getCurrentDataIndex(cts0).index;
    const moveCurrent2 = this.getCurrentDataIndex(cts1).index;
    const moveCount = Math.abs(moveCurrent1 - moveCurrent2);
    this.scrollOption.moveCount = moveCount;
    this.scrollOption.moveCurrent1 = Math.min(moveCurrent1, moveCurrent2);
    this.scrollOption.moveCurrent2 = Math.max(moveCurrent1, moveCurrent2);
    return;
  }
  let currentEachSpacing = xlength / this.scrollOption.moveCount;
  let itemCount = (this.opts.width - this.opts.area[1] - this.opts.area[3]) / currentEachSpacing;
  itemCount = itemCount <= 2 ? 2 : itemCount;
  itemCount = itemCount >= this.opts.categories.length ? this.opts.categories.length : itemCount;
  this.opts.animation = false;
  this.opts.xAxis.itemCount = itemCount;
  let offsetLeft = 0;
  let _getXAxisPoints0 = getXAxisPoints(this.opts.categories, this.opts, this.config), xAxisPoints = _getXAxisPoints0.xAxisPoints, startX = _getXAxisPoints0.startX, endX = _getXAxisPoints0.endX, eachSpacing = _getXAxisPoints0.eachSpacing;
  let currentLeft = eachSpacing * this.scrollOption.moveCurrent1;
  let screenWidth = endX - startX;
  let MaxLeft = screenWidth - eachSpacing * (xAxisPoints.length - 1);
  offsetLeft = -currentLeft + Math.min(ntcs[0].x, ntcs[1].x) - this.opts.area[3] - eachSpacing;
  if (offsetLeft > 0) {
    offsetLeft = 0;
  }
  if (offsetLeft < MaxLeft) {
    offsetLeft = MaxLeft;
  }
  this.scrollOption.currentOffset = offsetLeft;
  this.scrollOption.startTouchX = 0;
  this.scrollOption.distance = 0;
  calValidDistance(this, offsetLeft, this.opts.chartData, this.config, this.opts);
  this.opts._scrollDistance_ = offsetLeft;
  drawCharts.call(this, this.opts.type, this.opts, this.config, this.context);
};
uCharts.prototype.stopAnimation = function() {
  this.animationInstance && this.animationInstance.stop();
};
uCharts.prototype.addEventListener = function(type, listener) {
  this.uevent.addEventListener(type, listener);
};
uCharts.prototype.delEventListener = function(type) {
  this.uevent.delEventListener(type);
};
uCharts.prototype.getCurrentDataIndex = function(e) {
  var touches = null;
  if (e.changedTouches) {
    touches = e.changedTouches[0];
  } else {
    touches = e.mp.changedTouches[0];
  }
  if (touches) {
    let _touches$ = getTouches(touches, this.opts, e);
    if (this.opts.type === "pie" || this.opts.type === "ring") {
      return findPieChartCurrentIndex({
        x: _touches$.x,
        y: _touches$.y
      }, this.opts.chartData.pieData, this.opts);
    } else if (this.opts.type === "rose") {
      return findRoseChartCurrentIndex({
        x: _touches$.x,
        y: _touches$.y
      }, this.opts.chartData.pieData, this.opts);
    } else if (this.opts.type === "radar") {
      return findRadarChartCurrentIndex({
        x: _touches$.x,
        y: _touches$.y
      }, this.opts.chartData.radarData, this.opts.categories.length);
    } else if (this.opts.type === "funnel") {
      return findFunnelChartCurrentIndex({
        x: _touches$.x,
        y: _touches$.y
      }, this.opts.chartData.funnelData);
    } else if (this.opts.type === "map") {
      return findMapChartCurrentIndex({
        x: _touches$.x,
        y: _touches$.y
      }, this.opts);
    } else if (this.opts.type === "word") {
      return findWordChartCurrentIndex({
        x: _touches$.x,
        y: _touches$.y
      }, this.opts.chartData.wordCloudData);
    } else if (this.opts.type === "bar") {
      return findBarChartCurrentIndex({
        x: _touches$.x,
        y: _touches$.y
      }, this.opts.chartData.calPoints, this.opts, this.config, Math.abs(this.scrollOption.currentOffset));
    } else {
      return findCurrentIndex({
        x: _touches$.x,
        y: _touches$.y
      }, this.opts.chartData.calPoints, this.opts, this.config, Math.abs(this.scrollOption.currentOffset));
    }
  }
  return -1;
};
uCharts.prototype.getLegendDataIndex = function(e) {
  var touches = null;
  if (e.changedTouches) {
    touches = e.changedTouches[0];
  } else {
    touches = e.mp.changedTouches[0];
  }
  if (touches) {
    let _touches$ = getTouches(touches, this.opts, e);
    return findLegendIndex({
      x: _touches$.x,
      y: _touches$.y
    }, this.opts.chartData.legendData);
  }
  return -1;
};
uCharts.prototype.touchLegend = function(e) {
  var option = arguments.length > 1 && arguments[1] !== void 0 ? arguments[1] : {};
  var touches = null;
  if (e.changedTouches) {
    touches = e.changedTouches[0];
  } else {
    touches = e.mp.changedTouches[0];
  }
  if (touches) {
    getTouches(touches, this.opts, e);
    var index = this.getLegendDataIndex(e);
    if (index >= 0) {
      if (this.opts.type == "candle") {
        this.opts.seriesMA[index].show = !this.opts.seriesMA[index].show;
      } else {
        this.opts.series[index].show = !this.opts.series[index].show;
      }
      this.opts.animation = option.animation ? true : false;
      this.opts._scrollDistance_ = this.scrollOption.currentOffset;
      drawCharts.call(this, this.opts.type, this.opts, this.config, this.context);
    }
  }
};
uCharts.prototype.showToolTip = function(e) {
  var option = arguments.length > 1 && arguments[1] !== void 0 ? arguments[1] : {};
  var touches = null;
  if (e.changedTouches) {
    touches = e.changedTouches[0];
  } else {
    touches = e.mp.changedTouches[0];
  }
  if (!touches) {
    console.log("[uCharts] 未获取到event坐标信息");
  }
  var _touches$ = getTouches(touches, this.opts, e);
  var currentOffset = this.scrollOption.currentOffset;
  var opts = assign({}, this.opts, {
    _scrollDistance_: currentOffset,
    animation: false
  });
  if (this.opts.type === "line" || this.opts.type === "area" || this.opts.type === "column" || this.opts.type === "scatter" || this.opts.type === "bubble") {
    var current = this.getCurrentDataIndex(e);
    var index = option.index == void 0 ? current.index : option.index;
    if (index > -1 || index.length > 0) {
      var seriesData = getSeriesDataItem(this.opts.series, index, current.group);
      if (seriesData.length !== 0) {
        var _getToolTipData = getToolTipData(seriesData, this.opts, index, current.group, this.opts.categories, option), textList = _getToolTipData.textList, offset = _getToolTipData.offset;
        offset.y = _touches$.y;
        opts.tooltip = {
          textList: option.textList !== void 0 ? option.textList : textList,
          offset: option.offset !== void 0 ? option.offset : offset,
          option,
          index
        };
      }
    }
    drawCharts.call(this, opts.type, opts, this.config, this.context);
  }
  if (this.opts.type === "mount") {
    var index = option.index == void 0 ? this.getCurrentDataIndex(e).index : option.index;
    if (index > -1) {
      var opts = assign({}, this.opts, { animation: false });
      var seriesData = assign({}, opts._series_[index]);
      var textList = [{
        text: option.formatter ? option.formatter(seriesData, void 0, index, opts) : seriesData.name + ": " + seriesData.data,
        color: seriesData.color
      }];
      var offset = {
        x: opts.chartData.calPoints[index].x,
        y: _touches$.y
      };
      opts.tooltip = {
        textList: option.textList ? option.textList : textList,
        offset: option.offset !== void 0 ? option.offset : offset,
        option,
        index
      };
    }
    drawCharts.call(this, opts.type, opts, this.config, this.context);
  }
  if (this.opts.type === "bar") {
    var current = this.getCurrentDataIndex(e);
    var index = option.index == void 0 ? current.index : option.index;
    if (index > -1 || index.length > 0) {
      var seriesData = getSeriesDataItem(this.opts.series, index, current.group);
      if (seriesData.length !== 0) {
        var _getToolTipData = getToolTipData(seriesData, this.opts, index, current.group, this.opts.categories, option), textList = _getToolTipData.textList, offset = _getToolTipData.offset;
        offset.x = _touches$.x;
        opts.tooltip = {
          textList: option.textList !== void 0 ? option.textList : textList,
          offset: option.offset !== void 0 ? option.offset : offset,
          option,
          index
        };
      }
    }
    drawCharts.call(this, opts.type, opts, this.config, this.context);
  }
  if (this.opts.type === "mix") {
    var current = this.getCurrentDataIndex(e);
    var index = option.index == void 0 ? current.index : option.index;
    if (index > -1) {
      var currentOffset = this.scrollOption.currentOffset;
      var opts = assign({}, this.opts, {
        _scrollDistance_: currentOffset,
        animation: false
      });
      var seriesData = getSeriesDataItem(this.opts.series, index);
      if (seriesData.length !== 0) {
        var _getMixToolTipData = getMixToolTipData(seriesData, this.opts, index, this.opts.categories, option), textList = _getMixToolTipData.textList, offset = _getMixToolTipData.offset;
        offset.y = _touches$.y;
        opts.tooltip = {
          textList: option.textList ? option.textList : textList,
          offset: option.offset !== void 0 ? option.offset : offset,
          option,
          index
        };
      }
    }
    drawCharts.call(this, opts.type, opts, this.config, this.context);
  }
  if (this.opts.type === "candle") {
    var current = this.getCurrentDataIndex(e);
    var index = option.index == void 0 ? current.index : option.index;
    if (index > -1) {
      var currentOffset = this.scrollOption.currentOffset;
      var opts = assign({}, this.opts, {
        _scrollDistance_: currentOffset,
        animation: false
      });
      var seriesData = getSeriesDataItem(this.opts.series, index);
      if (seriesData.length !== 0) {
        var _getToolTipData = getCandleToolTipData(this.opts.series[0].data, seriesData, this.opts, index, this.opts.categories, this.opts.extra.candle), textList = _getToolTipData.textList, offset = _getToolTipData.offset;
        offset.y = _touches$.y;
        opts.tooltip = {
          textList: option.textList ? option.textList : textList,
          offset: option.offset !== void 0 ? option.offset : offset,
          option,
          index
        };
      }
    }
    drawCharts.call(this, opts.type, opts, this.config, this.context);
  }
  if (this.opts.type === "pie" || this.opts.type === "ring" || this.opts.type === "rose" || this.opts.type === "funnel") {
    var index = option.index == void 0 ? this.getCurrentDataIndex(e) : option.index;
    if (index > -1) {
      var opts = assign({}, this.opts, { animation: false });
      var seriesData = assign({}, opts._series_[index]);
      var textList = [{
        text: option.formatter ? option.formatter(seriesData, void 0, index, opts) : seriesData.name + ": " + seriesData.data,
        color: seriesData.color
      }];
      var offset = {
        x: _touches$.x,
        y: _touches$.y
      };
      opts.tooltip = {
        textList: option.textList ? option.textList : textList,
        offset: option.offset !== void 0 ? option.offset : offset,
        option,
        index
      };
    }
    drawCharts.call(this, opts.type, opts, this.config, this.context);
  }
  if (this.opts.type === "map") {
    var index = option.index == void 0 ? this.getCurrentDataIndex(e) : option.index;
    if (index > -1) {
      var opts = assign({}, this.opts, { animation: false });
      var seriesData = assign({}, this.opts.series[index]);
      seriesData.name = seriesData.properties.name;
      var textList = [{
        text: option.formatter ? option.formatter(seriesData, void 0, index, this.opts) : seriesData.name,
        color: seriesData.color
      }];
      var offset = {
        x: _touches$.x,
        y: _touches$.y
      };
      opts.tooltip = {
        textList: option.textList ? option.textList : textList,
        offset: option.offset !== void 0 ? option.offset : offset,
        option,
        index
      };
    }
    opts.updateData = false;
    drawCharts.call(this, opts.type, opts, this.config, this.context);
  }
  if (this.opts.type === "word") {
    var index = option.index == void 0 ? this.getCurrentDataIndex(e) : option.index;
    if (index > -1) {
      var opts = assign({}, this.opts, { animation: false });
      var seriesData = assign({}, this.opts.series[index]);
      var textList = [{
        text: option.formatter ? option.formatter(seriesData, void 0, index, this.opts) : seriesData.name,
        color: seriesData.color
      }];
      var offset = {
        x: _touches$.x,
        y: _touches$.y
      };
      opts.tooltip = {
        textList: option.textList ? option.textList : textList,
        offset: option.offset !== void 0 ? option.offset : offset,
        option,
        index
      };
    }
    opts.updateData = false;
    drawCharts.call(this, opts.type, opts, this.config, this.context);
  }
  if (this.opts.type === "radar") {
    var index = option.index == void 0 ? this.getCurrentDataIndex(e) : option.index;
    if (index > -1) {
      var opts = assign({}, this.opts, { animation: false });
      var seriesData = getSeriesDataItem(this.opts.series, index);
      if (seriesData.length !== 0) {
        var textList = seriesData.map((item) => {
          return {
            text: option.formatter ? option.formatter(item, this.opts.categories[index], index, this.opts) : item.name + ": " + item.data,
            color: item.color
          };
        });
        var offset = {
          x: _touches$.x,
          y: _touches$.y
        };
        opts.tooltip = {
          textList: option.textList ? option.textList : textList,
          offset: option.offset !== void 0 ? option.offset : offset,
          option,
          index
        };
      }
    }
    drawCharts.call(this, opts.type, opts, this.config, this.context);
  }
};
uCharts.prototype.translate = function(distance) {
  this.scrollOption = {
    currentOffset: distance,
    startTouchX: distance,
    distance: 0,
    lastMoveTime: 0
  };
  let opts = assign({}, this.opts, {
    _scrollDistance_: distance,
    animation: false
  });
  drawCharts.call(this, this.opts.type, opts, this.config, this.context);
};
uCharts.prototype.scrollStart = function(e) {
  var touches = null;
  if (e.changedTouches) {
    touches = e.changedTouches[0];
  } else {
    touches = e.mp.changedTouches[0];
  }
  var _touches$ = getTouches(touches, this.opts, e);
  if (touches && this.opts.enableScroll === true) {
    this.scrollOption.startTouchX = _touches$.x;
  }
};
uCharts.prototype.scroll = function(e) {
  if (this.scrollOption.lastMoveTime === 0) {
    this.scrollOption.lastMoveTime = Date.now();
  }
  let Limit = this.opts.touchMoveLimit || 60;
  let currMoveTime = Date.now();
  let duration = currMoveTime - this.scrollOption.lastMoveTime;
  if (duration < Math.floor(1e3 / Limit))
    return;
  if (this.scrollOption.startTouchX == 0)
    return;
  this.scrollOption.lastMoveTime = currMoveTime;
  var touches = null;
  if (e.changedTouches) {
    touches = e.changedTouches[0];
  } else {
    touches = e.mp.changedTouches[0];
  }
  if (touches && this.opts.enableScroll === true) {
    var _touches$ = getTouches(touches, this.opts, e);
    var _distance;
    _distance = _touches$.x - this.scrollOption.startTouchX;
    var currentOffset = this.scrollOption.currentOffset;
    var validDistance = calValidDistance(this, currentOffset + _distance, this.opts.chartData, this.config, this.opts);
    this.scrollOption.distance = _distance = validDistance - currentOffset;
    var opts = assign({}, this.opts, {
      _scrollDistance_: currentOffset + _distance,
      animation: false
    });
    this.opts = opts;
    drawCharts.call(this, opts.type, opts, this.config, this.context);
    return currentOffset + _distance;
  }
};
uCharts.prototype.scrollEnd = function(e) {
  if (this.opts.enableScroll === true) {
    var _scrollOption = this.scrollOption, currentOffset = _scrollOption.currentOffset, distance = _scrollOption.distance;
    this.scrollOption.currentOffset = currentOffset + distance;
    this.scrollOption.distance = 0;
    this.scrollOption.moveCount = 0;
  }
};
const color$1 = ["#1890FF", "#91CB74", "#FAC858", "#EE6666", "#73C0DE", "#3CA272", "#FC8452", "#9A60B4", "#ea7ccc"];
const formatDateTime = (timeStamp, returnType) => {
  var date = /* @__PURE__ */ new Date();
  date.setTime(timeStamp * 1e3);
  var y2 = date.getFullYear();
  var m2 = date.getMonth() + 1;
  m2 = m2 < 10 ? "0" + m2 : m2;
  var d2 = date.getDate();
  d2 = d2 < 10 ? "0" + d2 : d2;
  var h2 = date.getHours();
  h2 = h2 < 10 ? "0" + h2 : h2;
  var minute = date.getMinutes();
  var second = date.getSeconds();
  minute = minute < 10 ? "0" + minute : minute;
  second = second < 10 ? "0" + second : second;
  if (returnType == "full") {
    return y2 + "-" + m2 + "-" + d2 + " " + h2 + ":" + minute + ":" + second;
  }
  if (returnType == "y-m-d") {
    return y2 + "-" + m2 + "-" + d2;
  }
  if (returnType == "h:m") {
    return h2 + ":" + minute;
  }
  if (returnType == "h:m:s") {
    return h2 + ":" + minute + ":" + second;
  }
  return [y2, m2, d2, h2, minute, second];
};
const cfu = {
  //demotype为自定义图表类型，一般不需要自定义图表类型，只需要改根节点上对应的类型即可
  "type": ["pie", "ring", "rose", "word", "funnel", "map", "arcbar", "line", "column", "mount", "bar", "area", "radar", "gauge", "candle", "mix", "tline", "tarea", "scatter", "bubble", "demotype"],
  "range": ["饼状图", "圆环图", "玫瑰图", "词云图", "漏斗图", "地图", "圆弧进度条", "折线图", "柱状图", "山峰图", "条状图", "区域图", "雷达图", "仪表盘", "K线图", "混合图", "时间轴折线", "时间轴区域", "散点图", "气泡图", "自定义类型"],
  //增加自定义图表类型，如果需要categories，请在这里加入您的图表类型，例如最后的"demotype"
  //自定义类型时需要注意"tline","tarea","scatter","bubble"等时间轴（矢量x轴）类图表，没有categories，不需要加入categories
  "categories": ["line", "column", "mount", "bar", "area", "radar", "gauge", "candle", "mix", "demotype"],
  //instance为实例变量承载属性，不要删除
  "instance": {},
  //option为opts及eopts承载属性，不要删除
  "option": {},
  //下面是自定义format配置，因除H5端外的其他端无法通过props传递函数，只能通过此属性对应下标的方式来替换
  "formatter": {
    "yAxisDemo1": function(val, index, opts) {
      return val + "元";
    },
    "yAxisDemo2": function(val, index, opts) {
      return val.toFixed(2);
    },
    "xAxisDemo1": function(val, index, opts) {
      return val + "年";
    },
    "xAxisDemo2": function(val, index, opts) {
      return formatDateTime(val, "h:m");
    },
    "seriesDemo1": function(val, index, series, opts) {
      return val + "元";
    },
    "tooltipDemo1": function(item, category, index, opts) {
      if (index == 0) {
        return "随便用" + item.data + "年";
      } else {
        return "其他我没改" + item.data + "天";
      }
    },
    "pieDemo": function(val, index, series, opts) {
      if (index !== void 0) {
        return series[index].name + "：" + series[index].data + "元";
      }
    }
  },
  //这里演示了自定义您的图表类型的option，可以随意命名，之后在组件上 type="demotype" 后，组件会调用这个花括号里的option，如果组件上还存在opts参数，会将demotype与opts中option合并后渲染图表。
  "demotype": {
    //我这里把曲线图当做了自定义图表类型，您可以根据需要随意指定类型或配置
    "type": "line",
    "color": color$1,
    "padding": [15, 10, 0, 15],
    "xAxis": {
      "disableGrid": true
    },
    "yAxis": {
      "gridType": "dash",
      "dashLength": 2
    },
    "legend": {},
    "extra": {
      "line": {
        "type": "curve",
        "width": 2
      }
    }
  },
  //下面是自定义配置，请添加项目所需的通用配置
  "pie": {
    "type": "pie",
    "color": color$1,
    "padding": [5, 5, 5, 5],
    "extra": {
      "pie": {
        "activeOpacity": 0.5,
        "activeRadius": 10,
        "offsetAngle": 0,
        "labelWidth": 15,
        "border": true,
        "borderWidth": 3,
        "borderColor": "#FFFFFF"
      }
    }
  },
  "ring": {
    "type": "ring",
    "color": color$1,
    "padding": [5, 5, 5, 5],
    "rotate": false,
    "dataLabel": true,
    "legend": {
      "show": true,
      "position": "right",
      "lineHeight": 25
    },
    "title": {
      "name": "收益率",
      "fontSize": 15,
      "color": "#666666"
    },
    "subtitle": {
      "name": "70%",
      "fontSize": 25,
      "color": "#7cb5ec"
    },
    "extra": {
      "ring": {
        "ringWidth": 30,
        "activeOpacity": 0.5,
        "activeRadius": 10,
        "offsetAngle": 0,
        "labelWidth": 15,
        "border": true,
        "borderWidth": 3,
        "borderColor": "#FFFFFF"
      }
    }
  },
  "rose": {
    "type": "rose",
    "color": color$1,
    "padding": [5, 5, 5, 5],
    "legend": {
      "show": true,
      "position": "left",
      "lineHeight": 25
    },
    "extra": {
      "rose": {
        "type": "area",
        "minRadius": 50,
        "activeOpacity": 0.5,
        "activeRadius": 10,
        "offsetAngle": 0,
        "labelWidth": 15,
        "border": false,
        "borderWidth": 2,
        "borderColor": "#FFFFFF"
      }
    }
  },
  "word": {
    "type": "word",
    "color": color$1,
    "extra": {
      "word": {
        "type": "normal",
        "autoColors": false
      }
    }
  },
  "funnel": {
    "type": "funnel",
    "color": color$1,
    "padding": [15, 15, 0, 15],
    "extra": {
      "funnel": {
        "activeOpacity": 0.3,
        "activeWidth": 10,
        "border": true,
        "borderWidth": 2,
        "borderColor": "#FFFFFF",
        "fillOpacity": 1,
        "labelAlign": "right"
      }
    }
  },
  "map": {
    "type": "map",
    "color": color$1,
    "padding": [0, 0, 0, 0],
    "dataLabel": true,
    "extra": {
      "map": {
        "border": true,
        "borderWidth": 1,
        "borderColor": "#666666",
        "fillOpacity": 0.6,
        "activeBorderColor": "#F04864",
        "activeFillColor": "#FACC14",
        "activeFillOpacity": 1
      }
    }
  },
  "arcbar": {
    "type": "arcbar",
    "color": color$1,
    "title": {
      "name": "百分比",
      "fontSize": 25,
      "color": "#00FF00"
    },
    "subtitle": {
      "name": "默认标题",
      "fontSize": 15,
      "color": "#666666"
    },
    "extra": {
      "arcbar": {
        "type": "default",
        "width": 12,
        "backgroundColor": "#E9E9E9",
        "startAngle": 0.75,
        "endAngle": 0.25,
        "gap": 2
      }
    }
  },
  "line": {
    "type": "line",
    "color": color$1,
    "padding": [15, 10, 0, 15],
    "xAxis": {
      "disableGrid": true
    },
    "yAxis": {
      "gridType": "dash",
      "dashLength": 2
    },
    "legend": {},
    "extra": {
      "line": {
        "type": "straight",
        "width": 2
      }
    }
  },
  "tline": {
    "type": "line",
    "color": color$1,
    "padding": [15, 10, 0, 15],
    "xAxis": {
      "disableGrid": false,
      "boundaryGap": "justify"
    },
    "yAxis": {
      "gridType": "dash",
      "dashLength": 2,
      "data": [
        {
          "min": 0,
          "max": 80
        }
      ]
    },
    "legend": {},
    "extra": {
      "line": {
        "type": "curve",
        "width": 2
      }
    }
  },
  "tarea": {
    "type": "area",
    "color": color$1,
    "padding": [15, 10, 0, 15],
    "xAxis": {
      "disableGrid": true,
      "boundaryGap": "justify"
    },
    "yAxis": {
      "gridType": "dash",
      "dashLength": 2,
      "data": [
        {
          "min": 0,
          "max": 80
        }
      ]
    },
    "legend": {},
    "extra": {
      "area": {
        "type": "curve",
        "opacity": 0.2,
        "addLine": true,
        "width": 2,
        "gradient": true
      }
    }
  },
  "column": {
    "type": "column",
    "color": color$1,
    "padding": [15, 15, 0, 5],
    "xAxis": {
      "disableGrid": true
    },
    "yAxis": {
      "data": [{ "min": 0 }]
    },
    "legend": {},
    "extra": {
      "column": {
        "type": "group",
        "width": 30,
        "activeBgColor": "#000000",
        "activeBgOpacity": 0.08
      }
    }
  },
  "mount": {
    "type": "mount",
    "color": color$1,
    "padding": [15, 15, 0, 5],
    "xAxis": {
      "disableGrid": true
    },
    "yAxis": {
      "data": [{ "min": 0 }]
    },
    "legend": {},
    "extra": {
      "mount": {
        "type": "mount",
        "widthRatio": 1.5
      }
    }
  },
  "bar": {
    "type": "bar",
    "color": color$1,
    "padding": [15, 30, 0, 5],
    "xAxis": {
      "boundaryGap": "justify",
      "disableGrid": false,
      "min": 0,
      "axisLine": false
    },
    "yAxis": {},
    "legend": {},
    "extra": {
      "bar": {
        "type": "group",
        "width": 30,
        "meterBorde": 1,
        "meterFillColor": "#FFFFFF",
        "activeBgColor": "#000000",
        "activeBgOpacity": 0.08
      }
    }
  },
  "area": {
    "type": "area",
    "color": color$1,
    "padding": [15, 15, 0, 15],
    "xAxis": {
      "disableGrid": true
    },
    "yAxis": {
      "gridType": "dash",
      "dashLength": 2
    },
    "legend": {},
    "extra": {
      "area": {
        "type": "straight",
        "opacity": 0.2,
        "addLine": true,
        "width": 2,
        "gradient": false
      }
    }
  },
  "radar": {
    "type": "radar",
    "color": color$1,
    "padding": [5, 5, 5, 5],
    "dataLabel": false,
    "legend": {
      "show": true,
      "position": "right",
      "lineHeight": 25
    },
    "extra": {
      "radar": {
        "gridType": "radar",
        "gridColor": "#CCCCCC",
        "gridCount": 3,
        "opacity": 0.2,
        "max": 200
      }
    }
  },
  "gauge": {
    "type": "gauge",
    "color": color$1,
    "title": {
      "name": "66Km/H",
      "fontSize": 25,
      "color": "#2fc25b",
      "offsetY": 50
    },
    "subtitle": {
      "name": "实时速度",
      "fontSize": 15,
      "color": "#1890ff",
      "offsetY": -50
    },
    "extra": {
      "gauge": {
        "type": "default",
        "width": 30,
        "labelColor": "#666666",
        "startAngle": 0.75,
        "endAngle": 0.25,
        "startNumber": 0,
        "endNumber": 100,
        "labelFormat": "",
        "splitLine": {
          "fixRadius": 0,
          "splitNumber": 10,
          "width": 30,
          "color": "#FFFFFF",
          "childNumber": 5,
          "childWidth": 12
        },
        "pointer": {
          "width": 24,
          "color": "auto"
        }
      }
    }
  },
  "candle": {
    "type": "candle",
    "color": color$1,
    "padding": [15, 15, 0, 15],
    "enableScroll": true,
    "enableMarkLine": true,
    "dataLabel": false,
    "xAxis": {
      "labelCount": 4,
      "itemCount": 40,
      "disableGrid": true,
      "gridColor": "#CCCCCC",
      "gridType": "solid",
      "dashLength": 4,
      "scrollShow": true,
      "scrollAlign": "left",
      "scrollColor": "#A6A6A6",
      "scrollBackgroundColor": "#EFEBEF"
    },
    "yAxis": {},
    "legend": {},
    "extra": {
      "candle": {
        "color": {
          "upLine": "#f04864",
          "upFill": "#f04864",
          "downLine": "#2fc25b",
          "downFill": "#2fc25b"
        },
        "average": {
          "show": true,
          "name": ["MA5", "MA10", "MA30"],
          "day": [5, 10, 20],
          "color": ["#1890ff", "#2fc25b", "#facc14"]
        }
      },
      "markLine": {
        "type": "dash",
        "dashLength": 5,
        "data": [
          {
            "value": 2150,
            "lineColor": "#f04864",
            "showLabel": true
          },
          {
            "value": 2350,
            "lineColor": "#f04864",
            "showLabel": true
          }
        ]
      }
    }
  },
  "mix": {
    "type": "mix",
    "color": color$1,
    "padding": [15, 15, 0, 15],
    "xAxis": {
      "disableGrid": true
    },
    "yAxis": {
      "disabled": false,
      "disableGrid": false,
      "splitNumber": 5,
      "gridType": "dash",
      "dashLength": 4,
      "gridColor": "#CCCCCC",
      "padding": 10,
      "showTitle": true,
      "data": []
    },
    "legend": {},
    "extra": {
      "mix": {
        "column": {
          "width": 20
        }
      }
    }
  },
  "scatter": {
    "type": "scatter",
    "color": color$1,
    "padding": [15, 15, 0, 15],
    "dataLabel": false,
    "xAxis": {
      "disableGrid": false,
      "gridType": "dash",
      "splitNumber": 5,
      "boundaryGap": "justify",
      "min": 0
    },
    "yAxis": {
      "disableGrid": false,
      "gridType": "dash"
    },
    "legend": {},
    "extra": {
      "scatter": {}
    }
  },
  "bubble": {
    "type": "bubble",
    "color": color$1,
    "padding": [15, 15, 0, 15],
    "xAxis": {
      "disableGrid": false,
      "gridType": "dash",
      "splitNumber": 5,
      "boundaryGap": "justify",
      "min": 0,
      "max": 250
    },
    "yAxis": {
      "disableGrid": false,
      "gridType": "dash",
      "data": [{
        "min": 0,
        "max": 150
      }]
    },
    "legend": {},
    "extra": {
      "bubble": {
        "border": 2,
        "opacity": 0.5
      }
    }
  }
};
const color = ["#1890FF", "#91CB74", "#FAC858", "#EE6666", "#73C0DE", "#3CA272", "#FC8452", "#9A60B4", "#ea7ccc"];
const cfe = {
  //demotype为自定义图表类型
  "type": ["pie", "ring", "rose", "funnel", "line", "column", "area", "radar", "gauge", "candle", "demotype"],
  //增加自定义图表类型，如果需要categories，请在这里加入您的图表类型例如最后的"demotype"
  "categories": ["line", "column", "area", "radar", "gauge", "candle", "demotype"],
  //instance为实例变量承载属性，option为eopts承载属性，不要删除
  "instance": {},
  "option": {},
  //下面是自定义format配置，因除H5端外的其他端无法通过props传递函数，只能通过此属性对应下标的方式来替换
  "formatter": {
    "tooltipDemo1": function(res) {
      let result = "";
      for (let i2 in res) {
        if (i2 == 0) {
          result += res[i2].axisValueLabel + "年销售额";
        }
        let value = "--";
        if (res[i2].data !== null) {
          value = res[i2].data;
        }
        result += "\n" + res[i2].seriesName + "：" + value + " 万元";
      }
      return result;
    },
    legendFormat: function(name) {
      return "自定义图例+" + name;
    },
    yAxisFormatDemo: function(value, index) {
      return value + "元";
    },
    seriesFormatDemo: function(res) {
      return res.name + "年" + res.value + "元";
    }
  },
  //这里演示了自定义您的图表类型的option，可以随意命名，之后在组件上 type="demotype" 后，组件会调用这个花括号里的option，如果组件上还存在eopts参数，会将demotype与eopts中option合并后渲染图表。
  "demotype": {
    "color": color
    //在这里填写echarts的option即可
  },
  //下面是自定义配置，请添加项目所需的通用配置
  "column": {
    "color": color,
    "title": {
      "text": ""
    },
    "tooltip": {
      "trigger": "axis"
    },
    "grid": {
      "top": 30,
      "bottom": 50,
      "right": 15,
      "left": 40
    },
    "legend": {
      "bottom": "left"
    },
    "toolbox": {
      "show": false
    },
    "xAxis": {
      "type": "category",
      "axisLabel": {
        "color": "#666666"
      },
      "axisLine": {
        "lineStyle": {
          "color": "#CCCCCC"
        }
      },
      "boundaryGap": true,
      "data": []
    },
    "yAxis": {
      "type": "value",
      "axisTick": {
        "show": false
      },
      "axisLabel": {
        "color": "#666666"
      },
      "axisLine": {
        "lineStyle": {
          "color": "#CCCCCC"
        }
      }
    },
    "seriesTemplate": {
      "name": "",
      "type": "bar",
      "data": [],
      "barwidth": 20,
      "label": {
        "show": true,
        "color": "#666666",
        "position": "top"
      }
    }
  },
  "line": {
    "color": color,
    "title": {
      "text": ""
    },
    "tooltip": {
      "trigger": "axis"
    },
    "grid": {
      "top": 30,
      "bottom": 50,
      "right": 15,
      "left": 40
    },
    "legend": {
      "bottom": "left"
    },
    "toolbox": {
      "show": false
    },
    "xAxis": {
      "type": "category",
      "axisLabel": {
        "color": "#666666"
      },
      "axisLine": {
        "lineStyle": {
          "color": "#CCCCCC"
        }
      },
      "boundaryGap": true,
      "data": []
    },
    "yAxis": {
      "type": "value",
      "axisTick": {
        "show": false
      },
      "axisLabel": {
        "color": "#666666"
      },
      "axisLine": {
        "lineStyle": {
          "color": "#CCCCCC"
        }
      }
    },
    "seriesTemplate": {
      "name": "",
      "type": "line",
      "data": [],
      "barwidth": 20,
      "label": {
        "show": true,
        "color": "#666666",
        "position": "top"
      }
    }
  },
  "area": {
    "color": color,
    "title": {
      "text": ""
    },
    "tooltip": {
      "trigger": "axis"
    },
    "grid": {
      "top": 30,
      "bottom": 50,
      "right": 15,
      "left": 40
    },
    "legend": {
      "bottom": "left"
    },
    "toolbox": {
      "show": false
    },
    "xAxis": {
      "type": "category",
      "axisLabel": {
        "color": "#666666"
      },
      "axisLine": {
        "lineStyle": {
          "color": "#CCCCCC"
        }
      },
      "boundaryGap": true,
      "data": []
    },
    "yAxis": {
      "type": "value",
      "axisTick": {
        "show": false
      },
      "axisLabel": {
        "color": "#666666"
      },
      "axisLine": {
        "lineStyle": {
          "color": "#CCCCCC"
        }
      }
    },
    "seriesTemplate": {
      "name": "",
      "type": "line",
      "data": [],
      "areaStyle": {},
      "label": {
        "show": true,
        "color": "#666666",
        "position": "top"
      }
    }
  },
  "pie": {
    "color": color,
    "title": {
      "text": ""
    },
    "tooltip": {
      "trigger": "item"
    },
    "grid": {
      "top": 40,
      "bottom": 30,
      "right": 15,
      "left": 15
    },
    "legend": {
      "bottom": "left"
    },
    "seriesTemplate": {
      "name": "",
      "type": "pie",
      "data": [],
      "radius": "50%",
      "label": {
        "show": true,
        "color": "#666666",
        "position": "top"
      }
    }
  },
  "ring": {
    "color": color,
    "title": {
      "text": ""
    },
    "tooltip": {
      "trigger": "item"
    },
    "grid": {
      "top": 40,
      "bottom": 30,
      "right": 15,
      "left": 15
    },
    "legend": {
      "bottom": "left"
    },
    "seriesTemplate": {
      "name": "",
      "type": "pie",
      "data": [],
      "radius": ["40%", "70%"],
      "avoidLabelOverlap": false,
      "label": {
        "show": true,
        "color": "#666666",
        "position": "top"
      },
      "labelLine": {
        "show": true
      }
    }
  },
  "rose": {
    "color": color,
    "title": {
      "text": ""
    },
    "tooltip": {
      "trigger": "item"
    },
    "legend": {
      "top": "bottom"
    },
    "seriesTemplate": {
      "name": "",
      "type": "pie",
      "data": [],
      "radius": "55%",
      "center": ["50%", "50%"],
      "roseType": "area"
    }
  },
  "funnel": {
    "color": color,
    "title": {
      "text": ""
    },
    "tooltip": {
      "trigger": "item",
      "formatter": "{b} : {c}%"
    },
    "legend": {
      "top": "bottom"
    },
    "seriesTemplate": {
      "name": "",
      "type": "funnel",
      "left": "10%",
      "top": 60,
      "bottom": 60,
      "width": "80%",
      "min": 0,
      "max": 100,
      "minSize": "0%",
      "maxSize": "100%",
      "sort": "descending",
      "gap": 2,
      "label": {
        "show": true,
        "position": "inside"
      },
      "labelLine": {
        "length": 10,
        "lineStyle": {
          "width": 1,
          "type": "solid"
        }
      },
      "itemStyle": {
        "bordercolor": "#fff",
        "borderwidth": 1
      },
      "emphasis": {
        "label": {
          "fontSize": 20
        }
      },
      "data": []
    }
  },
  "gauge": {
    "color": color,
    "tooltip": {
      "formatter": "{a} <br/>{b} : {c}%"
    },
    "seriesTemplate": {
      "name": "业务指标",
      "type": "gauge",
      "detail": { "formatter": "{value}%" },
      "data": [{ "value": 50, "name": "完成率" }]
    }
  },
  "candle": {
    "xAxis": {
      "data": []
    },
    "yAxis": {},
    "color": color,
    "title": {
      "text": ""
    },
    "dataZoom": [
      {
        "type": "inside",
        "xAxisIndex": [0, 1],
        "start": 10,
        "end": 100
      },
      {
        "show": true,
        "xAxisIndex": [0, 1],
        "type": "slider",
        "bottom": 10,
        "start": 10,
        "end": 100
      }
    ],
    "seriesTemplate": {
      "name": "",
      "type": "k",
      "data": []
    }
  }
};
const loading1_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main$8 = {
  name: "loading1",
  data() {
    return {};
  }
};
function _sfc_render$7(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_view = index$h;
  return openBlock(), createBlock(_component_v_uni_view, { class: "container loading1" }, {
    default: withCtx(() => [
      createVNode(_component_v_uni_view, { class: "shape shape1" }),
      createVNode(_component_v_uni_view, { class: "shape shape2" }),
      createVNode(_component_v_uni_view, { class: "shape shape3" }),
      createVNode(_component_v_uni_view, { class: "shape shape4" })
    ]),
    _: 1
  });
}
const Loading1 = /* @__PURE__ */ _export_sfc(_sfc_main$8, [["render", _sfc_render$7], ["__scopeId", "data-v-022693e6"]]);
const loading2_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main$7 = {
  name: "loading2",
  data() {
    return {};
  }
};
function _sfc_render$6(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_view = index$h;
  return openBlock(), createBlock(_component_v_uni_view, { class: "container loading2" }, {
    default: withCtx(() => [
      createVNode(_component_v_uni_view, { class: "shape shape1" }),
      createVNode(_component_v_uni_view, { class: "shape shape2" }),
      createVNode(_component_v_uni_view, { class: "shape shape3" }),
      createVNode(_component_v_uni_view, { class: "shape shape4" })
    ]),
    _: 1
  });
}
const Loading2 = /* @__PURE__ */ _export_sfc(_sfc_main$7, [["render", _sfc_render$6], ["__scopeId", "data-v-235c8c15"]]);
const loading3_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main$6 = {
  name: "loading3",
  data() {
    return {};
  }
};
function _sfc_render$5(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_view = index$h;
  return openBlock(), createBlock(_component_v_uni_view, { class: "container loading3" }, {
    default: withCtx(() => [
      createVNode(_component_v_uni_view, { class: "shape shape1" }),
      createVNode(_component_v_uni_view, { class: "shape shape2" }),
      createVNode(_component_v_uni_view, { class: "shape shape3" }),
      createVNode(_component_v_uni_view, { class: "shape shape4" })
    ]),
    _: 1
  });
}
const Loading3 = /* @__PURE__ */ _export_sfc(_sfc_main$6, [["render", _sfc_render$5], ["__scopeId", "data-v-476835af"]]);
const loading4_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main$5 = {
  name: "loading5",
  data() {
    return {};
  }
};
function _sfc_render$4(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_view = index$h;
  return openBlock(), createBlock(_component_v_uni_view, { class: "container loading5" }, {
    default: withCtx(() => [
      createVNode(_component_v_uni_view, { class: "shape shape1" }),
      createVNode(_component_v_uni_view, { class: "shape shape2" }),
      createVNode(_component_v_uni_view, { class: "shape shape3" }),
      createVNode(_component_v_uni_view, { class: "shape shape4" })
    ]),
    _: 1
  });
}
const Loading4 = /* @__PURE__ */ _export_sfc(_sfc_main$5, [["render", _sfc_render$4], ["__scopeId", "data-v-218220bc"]]);
const loading5_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main$4 = {
  name: "loading6",
  data() {
    return {};
  }
};
function _sfc_render$3(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_view = index$h;
  return openBlock(), createBlock(_component_v_uni_view, { class: "container loading6" }, {
    default: withCtx(() => [
      createVNode(_component_v_uni_view, { class: "shape shape1" }),
      createVNode(_component_v_uni_view, { class: "shape shape2" }),
      createVNode(_component_v_uni_view, { class: "shape shape3" }),
      createVNode(_component_v_uni_view, { class: "shape shape4" })
    ]),
    _: 1
  });
}
const Loading5 = /* @__PURE__ */ _export_sfc(_sfc_main$4, [["render", _sfc_render$3], ["__scopeId", "data-v-26313e09"]]);
const _sfc_main$3 = {
  components: { Loading1, Loading2, Loading3, Loading4, Loading5 },
  name: "qiun-loading",
  props: {
    loadingType: {
      type: Number,
      default: 2
    }
  },
  data() {
    return {};
  }
};
function _sfc_render$2(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_Loading1 = resolveComponent("Loading1");
  const _component_Loading2 = resolveComponent("Loading2");
  const _component_Loading3 = resolveComponent("Loading3");
  const _component_Loading4 = resolveComponent("Loading4");
  const _component_Loading5 = resolveComponent("Loading5");
  const _component_v_uni_view = index$h;
  return openBlock(), createBlock(_component_v_uni_view, null, {
    default: withCtx(() => [
      $props.loadingType == 1 ? (openBlock(), createBlock(_component_Loading1, { key: 0 })) : createCommentVNode("", true),
      $props.loadingType == 2 ? (openBlock(), createBlock(_component_Loading2, { key: 1 })) : createCommentVNode("", true),
      $props.loadingType == 3 ? (openBlock(), createBlock(_component_Loading3, { key: 2 })) : createCommentVNode("", true),
      $props.loadingType == 4 ? (openBlock(), createBlock(_component_Loading4, { key: 3 })) : createCommentVNode("", true),
      $props.loadingType == 5 ? (openBlock(), createBlock(_component_Loading5, { key: 4 })) : createCommentVNode("", true)
    ]),
    _: 1
  });
}
const QiunLoading = /* @__PURE__ */ _export_sfc(_sfc_main$3, [["render", _sfc_render$2]]);
const qiunError_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main$2 = {
  name: "qiun-error",
  props: {
    errorMessage: {
      type: String,
      default: null
    }
  },
  data() {
    return {};
  }
};
function _sfc_render$1(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_view = index$h;
  return openBlock(), createBlock(_component_v_uni_view, { class: "chartsview" }, {
    default: withCtx(() => [
      createVNode(_component_v_uni_view, { class: "charts-error" }),
      createVNode(_component_v_uni_view, { class: "charts-font" }, {
        default: withCtx(() => [
          createTextVNode(toDisplayString($props.errorMessage == null ? "请点击重试" : $props.errorMessage), 1)
        ]),
        _: 1
      })
    ]),
    _: 1
  });
}
const QiunError = /* @__PURE__ */ _export_sfc(_sfc_main$2, [["render", _sfc_render$1], ["__scopeId", "data-v-01b91069"]]);
const qiunDataCharts_vue_vue_type_style_index_0_scoped_true_lang = "";
var that = {};
var rootdom = null;
function rddeepCloneAssign(origin = {}, ...args) {
  for (let i2 in args) {
    for (let key in args[i2]) {
      if (args[i2].hasOwnProperty(key)) {
        origin[key] = args[i2][key] && typeof args[i2][key] === "object" ? rddeepCloneAssign(Array.isArray(args[i2][key]) ? [] : {}, origin[key], args[i2][key]) : args[i2][key];
      }
    }
  }
  return origin;
}
function rdformatterAssign(args, formatter) {
  for (let key in args) {
    if (args.hasOwnProperty(key) && args[key] !== null && typeof args[key] === "object") {
      rdformatterAssign(args[key], formatter);
    } else if (key === "format" && typeof args[key] === "string") {
      args["formatter"] = formatter[args[key]] ? formatter[args[key]] : void 0;
    }
  }
  return args;
}
const _sfc_renderjs = {
  data() {
    return {
      rid: null
    };
  },
  mounted() {
    rootdom = { top: 0, left: 0 };
    let dm = document.querySelectorAll("uni-main")[0];
    if (dm === void 0) {
      dm = document.querySelectorAll("uni-page-wrapper")[0];
    }
    if (dm === void 0) {
      dm = document.getElementById("app");
    }
    rootdom = { top: dm.offsetTop, left: dm.offsetLeft };
    setTimeout(() => {
      if (this.rid === null) {
        this.$ownerInstance && this.$ownerInstance.callMethod("getRenderType");
      }
    }, 200);
  },
  destroyed() {
    delete cfu.option[this.rid];
    delete cfu.instance[this.rid];
    delete cfe.option[this.rid];
    delete cfe.instance[this.rid];
  },
  methods: {
    //==============以下是ECharts的方法====================
    ecinit(newVal, oldVal, owner, instance) {
      let cid = JSON.stringify(newVal.id);
      this.rid = cid;
      that[cid] = this.$ownerInstance || instance;
      let eopts = JSON.parse(JSON.stringify(newVal));
      let type = eopts.type;
      if (type && cfe.type.includes(type)) {
        cfe.option[cid] = rddeepCloneAssign({}, cfe[type], eopts);
      } else {
        cfe.option[cid] = rddeepCloneAssign({}, eopts);
      }
      let newData = eopts.chartData;
      if (newData) {
        if (cfe.option[cid].xAxis && cfe.option[cid].xAxis.type && cfe.option[cid].xAxis.type === "category") {
          cfe.option[cid].xAxis.data = newData.categories;
        }
        if (cfe.option[cid].yAxis && cfe.option[cid].yAxis.type && cfe.option[cid].yAxis.type === "category") {
          cfe.option[cid].yAxis.data = newData.categories;
        }
        cfe.option[cid].series = [];
        for (var i2 = 0; i2 < newData.series.length; i2++) {
          cfe.option[cid].seriesTemplate = cfe.option[cid].seriesTemplate ? cfe.option[cid].seriesTemplate : {};
          let Template = rddeepCloneAssign({}, cfe.option[cid].seriesTemplate, newData.series[i2]);
          cfe.option[cid].series.push(Template);
        }
      }
      if (typeof window.echarts === "object") {
        this.newEChart();
      } else {
        const script = document.createElement("script");
        const { origin, pathname } = window.location;
        const rooturl = origin + pathname;
        script.src = rooturl + "uni_modules/qiun-data-charts/static/h5/echarts.min.js";
        script.onload = this.newEChart;
        document.head.appendChild(script);
      }
    },
    ecresize(newVal, oldVal, owner, instance) {
      if (cfe.instance[this.rid]) {
        cfe.instance[this.rid].resize();
      }
    },
    newEChart() {
      let cid = this.rid;
      if (cfe.instance[cid] === void 0) {
        cfe.instance[cid] = echarts.init(that[cid].$el.children[0]);
        if (cfe.option[cid].ontap === true) {
          cfe.instance[cid].on("click", (resdata) => {
            let event = JSON.parse(JSON.stringify({
              x: resdata.event.offsetX,
              y: resdata.event.offsetY
            }));
            that[cid].callMethod("emitMsg", { name: "getIndex", params: { type: "getIndex", event, currentIndex: resdata.dataIndex, value: resdata.data, seriesName: resdata.seriesName, id: cid } });
          });
          cfe.instance[cid].on("highlight", (resdata) => {
            that[cid].callMethod("emitMsg", { name: "getHighlight", params: { type: "highlight", res: resdata, id: cid } });
          });
        }
        this.updataEChart(cid, cfe.option[cid]);
      } else {
        this.updataEChart(cid, cfe.option[cid]);
      }
    },
    updataEChart(cid, option) {
      option = rdformatterAssign(option, cfe.formatter);
      if (option.tooltip) {
        option.tooltip.show = option.tooltipShow ? true : false;
        option.tooltip.position = this.tooltipPosition();
        if (typeof option.tooltipFormat === "string" && cfe.formatter[option.tooltipFormat]) {
          option.tooltip.formatter = option.tooltip.formatter ? option.tooltip.formatter : cfe.formatter[option.tooltipFormat];
        }
      }
      if (option.series) {
        for (let i2 in option.series) {
          let linearGradient = option.series[i2].linearGradient;
          if (linearGradient) {
            option.series[i2].color = new echarts.graphic.LinearGradient(linearGradient[0], linearGradient[1], linearGradient[2], linearGradient[3], linearGradient[4]);
          }
        }
      }
      cfe.instance[cid].setOption(option, option.notMerge);
      cfe.instance[cid].on("finished", function() {
        that[cid].callMethod("emitMsg", { name: "complete", params: { type: "complete", complete: true, id: cid } });
        if (cfe.instance[cid]) {
          cfe.instance[cid].off("finished");
        }
      });
    },
    tooltipPosition() {
      return (point, params, dom, rect, size) => {
        let x2 = point[0];
        let y2 = point[1];
        let viewWidth = size.viewSize[0];
        let viewHeight = size.viewSize[1];
        let boxWidth = size.contentSize[0];
        let boxHeight = size.contentSize[1];
        let posX = x2 + 30;
        let posY = y2 + 30;
        if (posX + boxWidth > viewWidth) {
          posX = x2 - boxWidth - 30;
        }
        if (posY + boxHeight > viewHeight) {
          posY = y2 - boxHeight - 30;
        }
        return [posX, posY];
      };
    },
    //==============以下是uCharts的方法====================
    ucinit(newVal, oldVal, owner, instance) {
      if (JSON.stringify(newVal) == JSON.stringify(oldVal)) {
        return;
      }
      if (!newVal.canvasId) {
        return;
      }
      let cid = JSON.parse(JSON.stringify(newVal.canvasId));
      this.rid = cid;
      that[cid] = this.$ownerInstance || instance;
      cfu.option[cid] = JSON.parse(JSON.stringify(newVal));
      cfu.option[cid] = rdformatterAssign(cfu.option[cid], cfu.formatter);
      let canvasdom = document.getElementById(cid);
      if (canvasdom && canvasdom.children[0]) {
        cfu.option[cid].context = canvasdom.children[0].getContext("2d");
        if (cfu.instance[cid] && cfu.option[cid] && cfu.option[cid].update === true) {
          this.updataUChart();
        } else {
          setTimeout(() => {
            cfu.option[cid].context.restore();
            cfu.option[cid].context.save();
            this.newUChart();
          }, 100);
        }
      }
    },
    newUChart() {
      let cid = this.rid;
      cfu.instance[cid] = new uCharts(cfu.option[cid]);
      cfu.instance[cid].addEventListener("renderComplete", () => {
        that[cid].callMethod("emitMsg", { name: "complete", params: { type: "complete", complete: true, id: cid } });
        cfu.instance[cid].delEventListener("renderComplete");
      });
      cfu.instance[cid].addEventListener("scrollLeft", () => {
        that[cid].callMethod("emitMsg", { name: "scrollLeft", params: { type: "scrollLeft", scrollLeft: true, id: cid } });
      });
      cfu.instance[cid].addEventListener("scrollRight", () => {
        that[cid].callMethod("emitMsg", { name: "scrollRight", params: { type: "scrollRight", scrollRight: true, id: cid } });
      });
    },
    updataUChart() {
      let cid = this.rid;
      cfu.instance[cid].updateData(cfu.option[cid]);
    },
    tooltipDefault(item, category, index, opts) {
      if (category) {
        let data = item.data;
        if (typeof item.data === "object") {
          data = item.data.value;
        }
        return category + " " + item.name + ":" + data;
      } else {
        if (item.properties && item.properties.name) {
          return item.properties.name;
        } else {
          return item.name + ":" + item.data;
        }
      }
    },
    showTooltip(e, cid) {
      let tc = cfu.option[cid].tooltipCustom;
      if (tc && tc !== void 0 && tc !== null) {
        let offset = void 0;
        if (tc.x >= 0 && tc.y >= 0) {
          offset = { x: tc.x, y: tc.y + 10 };
        }
        cfu.instance[cid].showToolTip(e, {
          index: tc.index,
          offset,
          textList: tc.textList,
          formatter: (item, category, index, opts) => {
            if (typeof cfu.option[cid].tooltipFormat === "string" && cfu.formatter[cfu.option[cid].tooltipFormat]) {
              return cfu.formatter[cfu.option[cid].tooltipFormat](item, category, index, opts);
            } else {
              return this.tooltipDefault(item, category, index, opts);
            }
          }
        });
      } else {
        cfu.instance[cid].showToolTip(e, {
          formatter: (item, category, index, opts) => {
            if (typeof cfu.option[cid].tooltipFormat === "string" && cfu.formatter[cfu.option[cid].tooltipFormat]) {
              return cfu.formatter[cfu.option[cid].tooltipFormat](item, category, index, opts);
            } else {
              return this.tooltipDefault(item, category, index, opts);
            }
          }
        });
      }
    },
    tap(e) {
      let cid = this.rid;
      let ontap = cfu.option[cid].ontap;
      let tooltipShow = cfu.option[cid].tooltipShow;
      let tapLegend = cfu.option[cid].tapLegend;
      if (ontap == false)
        return;
      let currentIndex = null;
      let legendIndex = null;
      let rchartdom = document.getElementById("UC" + cid).getBoundingClientRect();
      let tmpe = {};
      if (e.detail.x) {
        tmpe = { x: e.detail.x - rchartdom.left, y: e.detail.y - rchartdom.top + rootdom.top };
      } else {
        tmpe = { x: e.clientX - rchartdom.left, y: e.clientY - rchartdom.top + rootdom.top };
      }
      e.changedTouches = [];
      e.changedTouches.unshift(tmpe);
      currentIndex = cfu.instance[cid].getCurrentDataIndex(e);
      legendIndex = cfu.instance[cid].getLegendDataIndex(e);
      if (tapLegend === true) {
        cfu.instance[cid].touchLegend(e);
      }
      if (tooltipShow == true) {
        this.showTooltip(e, cid);
      }
      that[cid].callMethod("emitMsg", { name: "getIndex", params: { type: "getIndex", event: tmpe, currentIndex, legendIndex, id: cid, opts: cfu.instance[cid].opts } });
    },
    touchStart(e) {
      let cid = this.rid;
      let ontouch = cfu.option[cid].ontouch;
      if (ontouch == false)
        return;
      if (cfu.option[cid].enableScroll === true && e.touches.length == 1) {
        cfu.instance[cid].scrollStart(e);
      }
      that[cid].callMethod("emitMsg", { name: "getTouchStart", params: { type: "touchStart", event: e.changedTouches[0], id: cid } });
    },
    touchMove(e) {
      let cid = this.rid;
      let ontouch = cfu.option[cid].ontouch;
      if (ontouch == false)
        return;
      if (cfu.option[cid].enableScroll === true && e.changedTouches.length == 1) {
        cfu.instance[cid].scroll(e);
      }
      if (cfu.option[cid].ontap === true && cfu.option[cid].enableScroll === false && cfu.option[cid].onmovetip === true) {
        let rchartdom = document.getElementById("UC" + cid).getBoundingClientRect();
        let tmpe = { x: e.changedTouches[0].clientX - rchartdom.left, y: e.changedTouches[0].clientY - rchartdom.top + rootdom.top };
        e.changedTouches.unshift(tmpe);
        if (cfu.option[cid].tooltipShow === true) {
          this.showTooltip(e, cid);
        }
      }
      if (ontouch === true && cfu.option[cid].enableScroll === true && cfu.option[cid].onzoom === true && e.changedTouches.length == 2) {
        cfu.instance[cid].dobuleZoom(e);
      }
      that[cid].callMethod("emitMsg", { name: "getTouchMove", params: { type: "touchMove", event: e.changedTouches[0], id: cid } });
    },
    touchEnd(e) {
      let cid = this.rid;
      let ontouch = cfu.option[cid].ontouch;
      if (ontouch == false)
        return;
      if (cfu.option[cid].enableScroll === true && e.touches.length == 0) {
        cfu.instance[cid].scrollEnd(e);
      }
      that[cid].callMethod("emitMsg", { name: "getTouchEnd", params: { type: "touchEnd", event: e.changedTouches[0], id: cid } });
    },
    mouseDown(e) {
      let cid = this.rid;
      let onmouse = cfu.option[cid].onmouse;
      if (onmouse == false)
        return;
      let rchartdom = document.getElementById("UC" + cid).getBoundingClientRect();
      let tmpe = {};
      tmpe = { x: e.clientX - rchartdom.left, y: e.clientY - rchartdom.top + rootdom.top };
      e.changedTouches = [];
      e.changedTouches.unshift(tmpe);
      cfu.instance[cid].scrollStart(e);
      cfu.option[cid].mousedown = true;
      that[cid].callMethod("emitMsg", { name: "getTouchStart", params: { type: "mouseDown", event: tmpe, id: cid } });
    },
    mouseMove(e) {
      let cid = this.rid;
      let onmouse = cfu.option[cid].onmouse;
      let tooltipShow = cfu.option[cid].tooltipShow;
      if (onmouse == false)
        return;
      let rchartdom = document.getElementById("UC" + cid).getBoundingClientRect();
      let tmpe = {};
      tmpe = { x: e.clientX - rchartdom.left, y: e.clientY - rchartdom.top + rootdom.top };
      e.changedTouches = [];
      e.changedTouches.unshift(tmpe);
      if (cfu.option[cid].mousedown) {
        cfu.instance[cid].scroll(e);
        that[cid].callMethod("emitMsg", { name: "getTouchMove", params: { type: "mouseMove", event: tmpe, id: cid } });
      } else if (cfu.instance[cid]) {
        if (tooltipShow == true) {
          this.showTooltip(e, cid);
        }
      }
    },
    mouseUp(e) {
      let cid = this.rid;
      let onmouse = cfu.option[cid].onmouse;
      if (onmouse == false)
        return;
      let rchartdom = document.getElementById("UC" + cid).getBoundingClientRect();
      let tmpe = {};
      tmpe = { x: e.clientX - rchartdom.left, y: e.clientY - rchartdom.top + rootdom.top };
      e.changedTouches = [];
      e.changedTouches.unshift(tmpe);
      cfu.instance[cid].scrollEnd(e);
      cfu.option[cid].mousedown = false;
      that[cid].callMethod("emitMsg", { name: "getTouchEnd", params: { type: "mouseUp", event: tmpe, id: cid } });
    }
  }
};
const block0 = (Comp) => {
  if (!Comp.$renderjs) {
    Comp.$renderjs = [];
  }
  Comp.$renderjs.push("rdcharts");
  if (!Comp.mixins) {
    Comp.mixins = [];
  }
  Comp.mixins.push({ beforeCreate() {
    this["rdcharts"] = this;
  }, mounted() {
    this.$ownerInstance = this.$gcd(this, true);
  } });
  Comp.mixins.push(_sfc_renderjs);
};
function deepCloneAssign(origin = {}, ...args) {
  for (let i2 in args) {
    for (let key in args[i2]) {
      if (args[i2].hasOwnProperty(key)) {
        origin[key] = args[i2][key] && typeof args[i2][key] === "object" ? deepCloneAssign(Array.isArray(args[i2][key]) ? [] : {}, origin[key], args[i2][key]) : args[i2][key];
      }
    }
  }
  return origin;
}
function formatterAssign(args, formatter) {
  for (let key in args) {
    if (args.hasOwnProperty(key) && args[key] !== null && typeof args[key] === "object") {
      formatterAssign(args[key], formatter);
    } else if (key === "format" && typeof args[key] === "string") {
      args["formatter"] = formatter[args[key]] ? formatter[args[key]] : void 0;
    }
  }
  return args;
}
function getFormatDate(date) {
  var seperator = "-";
  var year = date.getFullYear();
  var month = date.getMonth() + 1;
  var strDate = date.getDate();
  if (month >= 1 && month <= 9) {
    month = "0" + month;
  }
  if (strDate >= 0 && strDate <= 9) {
    strDate = "0" + strDate;
  }
  var currentdate = year + seperator + month + seperator + strDate;
  return currentdate;
}
function debounce(fn, wait) {
  let timer = false;
  return function() {
    clearTimeout(timer);
    timer && clearTimeout(timer);
    timer = setTimeout(() => {
      timer = false;
      fn.apply(this, arguments);
    }, wait);
  };
}
const _sfc_main$1 = {
  name: "qiun-data-charts",
  mixins: [rn.mixinDatacom],
  components: { QiunLoading, QiunError },
  props: {
    type: {
      type: String,
      default: null
    },
    canvasId: {
      type: String,
      default: "uchartsid"
    },
    canvas2d: {
      type: Boolean,
      default: false
    },
    background: {
      type: String,
      default: "rgba(0,0,0,0)"
    },
    animation: {
      type: Boolean,
      default: true
    },
    chartData: {
      type: Object,
      default() {
        return {
          categories: [],
          series: []
        };
      }
    },
    opts: {
      type: Object,
      default() {
        return {};
      }
    },
    eopts: {
      type: Object,
      default() {
        return {};
      }
    },
    loadingType: {
      type: Number,
      default: 2
    },
    errorShow: {
      type: Boolean,
      default: true
    },
    errorReload: {
      type: Boolean,
      default: true
    },
    errorMessage: {
      type: String,
      default: null
    },
    inScrollView: {
      type: Boolean,
      default: false
    },
    reshow: {
      type: Boolean,
      default: false
    },
    reload: {
      type: Boolean,
      default: false
    },
    disableScroll: {
      type: Boolean,
      default: false
    },
    optsWatch: {
      type: Boolean,
      default: true
    },
    onzoom: {
      type: Boolean,
      default: false
    },
    ontap: {
      type: Boolean,
      default: true
    },
    ontouch: {
      type: Boolean,
      default: false
    },
    onmouse: {
      type: Boolean,
      default: true
    },
    onmovetip: {
      type: Boolean,
      default: false
    },
    echartsH5: {
      type: Boolean,
      default: false
    },
    echartsApp: {
      type: Boolean,
      default: false
    },
    tooltipShow: {
      type: Boolean,
      default: true
    },
    tooltipFormat: {
      type: String,
      default: void 0
    },
    tooltipCustom: {
      type: Object,
      default: void 0
    },
    startDate: {
      type: String,
      default: void 0
    },
    endDate: {
      type: String,
      default: void 0
    },
    textEnum: {
      type: Array,
      default() {
        return [];
      }
    },
    groupEnum: {
      type: Array,
      default() {
        return [];
      }
    },
    pageScrollTop: {
      type: Number,
      default: 0
    },
    directory: {
      type: String,
      default: "/"
    },
    tapLegend: {
      type: Boolean,
      default: true
    },
    menus: {
      type: Array,
      default() {
        return [];
      }
    }
  },
  data() {
    return {
      cid: "uchartsid",
      inWx: false,
      inAli: false,
      inTt: false,
      inBd: false,
      inH5: false,
      inApp: false,
      inWin: false,
      type2d: true,
      disScroll: false,
      openmouse: false,
      pixel: 1,
      cWidth: 375,
      cHeight: 250,
      showchart: false,
      echarts: false,
      echartsResize: false,
      uchartsOpts: {},
      echartsOpts: {},
      drawData: {},
      lastDrawTime: null
    };
  },
  created() {
    this.cid = this.canvasId;
    if (this.canvasId == "uchartsid" || this.canvasId == "") {
      this.cid = uni.$koca.guid(16, true);
    }
    const systemInfo = getSystemInfoSync();
    if (systemInfo.platform === "windows" || systemInfo.platform === "mac") {
      this.inWin = true;
    }
    this.type2d = false;
    this.disScroll = this.disableScroll;
  },
  mounted() {
    this.inH5 = true;
    if (this.inWin === true) {
      this.openmouse = this.onmouse;
    }
    if (this.echartsH5 === true) {
      this.echarts = true;
    }
    this.$nextTick(() => {
      this.beforeInit();
    });
    const time = this.inH5 ? 500 : 200;
    const _this = this;
    onWindowResize(
      debounce(function(res) {
        if (_this.mixinDatacomLoading == true) {
          return;
        }
        let errmsg = _this.mixinDatacomErrorMessage;
        if (errmsg !== null && errmsg !== "null" && errmsg !== "") {
          return;
        }
        if (_this.echarts) {
          _this.echartsResize = !_this.echartsResize;
        } else {
          _this.resizeHandler();
        }
      }, time)
    );
  },
  destroyed() {
    if (this.echarts === true) {
      delete cfe.option[this.cid];
      delete cfe.instance[this.cid];
    } else {
      delete cfu.option[this.cid];
      delete cfu.instance[this.cid];
    }
    offWindowResize(() => {
    });
  },
  watch: {
    chartDataProps: {
      handler(val, oldval) {
        if (typeof val === "object") {
          if (JSON.stringify(val) !== JSON.stringify(oldval)) {
            this._clearChart();
            if (val.series && val.series.length > 0) {
              this.beforeInit();
            } else {
              this.mixinDatacomLoading = true;
              this.showchart = false;
              this.mixinDatacomErrorMessage = null;
            }
          }
        } else {
          this.mixinDatacomLoading = false;
          this._clearChart();
          this.showchart = false;
          this.mixinDatacomErrorMessage = "参数错误：chartData数据类型错误";
        }
      },
      immediate: false,
      deep: true
    },
    localdata: {
      handler(val, oldval) {
        if (JSON.stringify(val) !== JSON.stringify(oldval)) {
          if (val.length > 0) {
            this.beforeInit();
          } else {
            this.mixinDatacomLoading = true;
            this._clearChart();
            this.showchart = false;
            this.mixinDatacomErrorMessage = null;
          }
        }
      },
      immediate: false,
      deep: true
    },
    optsProps: {
      handler(val, oldval) {
        if (typeof val === "object") {
          if (JSON.stringify(val) !== JSON.stringify(oldval) && this.echarts === false && this.optsWatch == true) {
            this.checkData(this.drawData);
          }
        } else {
          this.mixinDatacomLoading = false;
          this._clearChart();
          this.showchart = false;
          this.mixinDatacomErrorMessage = "参数错误：opts数据类型错误";
        }
      },
      immediate: false,
      deep: true
    },
    eoptsProps: {
      handler(val, oldval) {
        if (typeof val === "object") {
          if (JSON.stringify(val) !== JSON.stringify(oldval) && this.echarts === true) {
            this.checkData(this.drawData);
          }
        } else {
          this.mixinDatacomLoading = false;
          this.showchart = false;
          this.mixinDatacomErrorMessage = "参数错误：eopts数据类型错误";
        }
      },
      immediate: false,
      deep: true
    },
    reshow(val, oldval) {
      if (val === true && this.mixinDatacomLoading === false) {
        setTimeout(() => {
          this.mixinDatacomErrorMessage = null;
          this.echartsResize = !this.echartsResize;
          this.checkData(this.drawData);
        }, 200);
      }
    },
    reload(val, oldval) {
      if (val === true) {
        this.showchart = false;
        this.mixinDatacomErrorMessage = null;
        this.reloading();
      }
    },
    mixinDatacomErrorMessage(val, oldval) {
      if (val) {
        this.emitMsg({
          name: "error",
          params: {
            type: "error",
            errorShow: this.errorShow,
            msg: val,
            id: this.cid
          }
        });
        if (this.errorShow) {
          console.log("[秋云图表组件]" + val);
        }
      }
    },
    errorMessage(val, oldval) {
      if (val && this.errorShow && val !== null && val !== "null" && val !== "") {
        this.showchart = false;
        this.mixinDatacomLoading = false;
        this.mixinDatacomErrorMessage = val;
      } else {
        this.showchart = false;
        this.mixinDatacomErrorMessage = null;
        this.reloading();
      }
    }
  },
  computed: {
    optsProps() {
      return JSON.parse(JSON.stringify(this.opts));
    },
    eoptsProps() {
      return JSON.parse(JSON.stringify(this.eopts));
    },
    chartDataProps() {
      return JSON.parse(JSON.stringify(this.chartData));
    }
  },
  methods: {
    beforeInit() {
      this.mixinDatacomErrorMessage = null;
      if (typeof this.chartData === "object" && this.chartData != null && this.chartData.series !== void 0 && this.chartData.series.length > 0) {
        this.drawData = deepCloneAssign({}, this.chartData);
        this.mixinDatacomLoading = false;
        this.showchart = true;
        this.checkData(this.chartData);
      } else if (this.localdata.length > 0) {
        this.mixinDatacomLoading = false;
        this.showchart = true;
        this.localdataInit(this.localdata);
      } else if (this.collection !== "") {
        this.mixinDatacomLoading = false;
        this.getCloudData();
      } else {
        this.mixinDatacomLoading = true;
      }
    },
    localdataInit(resdata) {
      if (this.groupEnum.length > 0) {
        for (let i2 = 0; i2 < resdata.length; i2++) {
          for (let j2 = 0; j2 < this.groupEnum.length; j2++) {
            if (resdata[i2].group === this.groupEnum[j2].value) {
              resdata[i2].group = this.groupEnum[j2].text;
            }
          }
        }
      }
      if (this.textEnum.length > 0) {
        for (let i2 = 0; i2 < resdata.length; i2++) {
          for (let j2 = 0; j2 < this.textEnum.length; j2++) {
            if (resdata[i2].text === this.textEnum[j2].value) {
              resdata[i2].text = this.textEnum[j2].text;
            }
          }
        }
      }
      let needCategories = false;
      let tmpData = { categories: [], series: [] };
      let tmpcategories = [];
      let tmpseries = [];
      if (this.echarts === true) {
        needCategories = cfe.categories.includes(this.type);
      } else {
        needCategories = cfu.categories.includes(this.type);
      }
      if (needCategories === true) {
        if (this.chartData && this.chartData.categories && this.chartData.categories.length > 0) {
          tmpcategories = this.chartData.categories;
        } else {
          if (this.startDate && this.endDate) {
            let idate = new Date(this.startDate);
            let edate = new Date(this.endDate);
            while (idate <= edate) {
              tmpcategories.push(getFormatDate(idate));
              idate = idate.setDate(idate.getDate() + 1);
              idate = new Date(idate);
            }
          } else {
            let tempckey = {};
            resdata.map(function(item, index) {
              if (item.text != void 0 && !tempckey[item.text]) {
                tmpcategories.push(item.text);
                tempckey[item.text] = true;
              }
            });
          }
        }
        tmpData.categories = tmpcategories;
      }
      let tempskey = {};
      resdata.map(function(item, index) {
        if (item.group != void 0 && !tempskey[item.group]) {
          tmpseries.push({ name: item.group, data: [] });
          tempskey[item.group] = true;
        }
      });
      if (tmpseries.length == 0) {
        tmpseries = [{ name: "默认分组", data: [] }];
        if (needCategories === true) {
          for (let j2 = 0; j2 < tmpcategories.length; j2++) {
            let seriesdata = 0;
            for (let i2 = 0; i2 < resdata.length; i2++) {
              if (resdata[i2].text == tmpcategories[j2]) {
                seriesdata = resdata[i2].value;
              }
            }
            tmpseries[0].data.push(seriesdata);
          }
        } else {
          for (let i2 = 0; i2 < resdata.length; i2++) {
            tmpseries[0].data.push({
              name: resdata[i2].text,
              value: resdata[i2].value
            });
          }
        }
      } else {
        for (let k2 = 0; k2 < tmpseries.length; k2++) {
          if (tmpcategories.length > 0) {
            for (let j2 = 0; j2 < tmpcategories.length; j2++) {
              let seriesdata = 0;
              for (let i2 = 0; i2 < resdata.length; i2++) {
                if (tmpseries[k2].name == resdata[i2].group && resdata[i2].text == tmpcategories[j2]) {
                  seriesdata = resdata[i2].value;
                }
              }
              tmpseries[k2].data.push(seriesdata);
            }
          } else {
            for (let i2 = 0; i2 < resdata.length; i2++) {
              if (tmpseries[k2].name == resdata[i2].group) {
                tmpseries[k2].data.push(resdata[i2].value);
              }
            }
          }
        }
      }
      tmpData.series = tmpseries;
      this.drawData = deepCloneAssign({}, tmpData);
      this.checkData(tmpData);
    },
    reloading() {
      if (this.errorReload === false) {
        return;
      }
      this.showchart = false;
      this.mixinDatacomErrorMessage = null;
      if (this.collection !== "") {
        this.mixinDatacomLoading = false;
        this.onMixinDatacomPropsChange(true);
      } else {
        this.beforeInit();
      }
    },
    checkData(anyData) {
      let cid = this.cid;
      if (this.echarts === true) {
        cfe.option[cid] = deepCloneAssign({}, this.eopts);
        cfe.option[cid].id = cid;
        cfe.option[cid].type = this.type;
      } else {
        if (this.type && cfu.type.includes(this.type)) {
          cfu.option[cid] = deepCloneAssign({}, cfu[this.type], this.opts);
          cfu.option[cid].canvasId = cid;
        } else {
          this.mixinDatacomLoading = false;
          this.showchart = false;
          this.mixinDatacomErrorMessage = "参数错误：props参数中type类型不正确";
        }
      }
      let newData = deepCloneAssign({}, anyData);
      if (newData.series !== void 0 && newData.series.length > 0) {
        this.mixinDatacomErrorMessage = null;
        if (this.echarts === true) {
          cfe.option[cid].chartData = newData;
          this.$nextTick(() => {
            this.init();
          });
        } else {
          cfu.option[cid].categories = newData.categories;
          cfu.option[cid].series = newData.series;
          this.$nextTick(() => {
            this.init();
          });
        }
      }
    },
    resizeHandler() {
      let currTime = Date.now();
      let lastDrawTime = this.lastDrawTime ? this.lastDrawTime : currTime - 3e3;
      let duration = currTime - lastDrawTime;
      if (duration < 1e3)
        return;
      createSelectorQuery().in(this).select("#ChartBoxId" + this.cid).boundingClientRect((data) => {
        this.showchart = true;
        if (data.width > 0 && data.height > 0) {
          if (data.width !== this.cWidth || data.height !== this.cHeight) {
            this.checkData(this.drawData);
          }
        }
      }).exec();
    },
    getCloudData() {
      if (this.mixinDatacomLoading == true) {
        return;
      }
      this.mixinDatacomLoading = true;
      this.mixinDatacomGet().then((res) => {
        this.mixinDatacomResData = res.result.data;
        this.localdataInit(this.mixinDatacomResData);
      }).catch((err) => {
        this.mixinDatacomLoading = false;
        this.showchart = false;
        this.mixinDatacomErrorMessage = "请求错误：" + err;
      });
    },
    onMixinDatacomPropsChange(needReset, changed) {
      if (needReset == true && this.collection !== "") {
        this.showchart = false;
        this.mixinDatacomErrorMessage = null;
        this._clearChart();
        this.getCloudData();
      }
    },
    _clearChart() {
      let cid = this.cid;
      if (this.echrts !== true && cfu.option[cid] && cfu.option[cid].context) {
        const ctx = cfu.option[cid].context;
        if (typeof ctx === "object" && !cfu.option[cid].update) {
          ctx.clearRect(0, 0, this.cWidth, this.cHeight);
          ctx.draw();
        }
      }
    },
    init() {
      let cid = this.cid;
      createSelectorQuery().in(this).select("#ChartBoxId" + cid).boundingClientRect((data) => {
        if (data.width > 0 && data.height > 0) {
          this.mixinDatacomLoading = false;
          this.showchart = true;
          this.lastDrawTime = Date.now();
          this.cWidth = data.width;
          this.cHeight = data.height;
          if (this.echarts !== true) {
            cfu.option[cid].background = this.background == "rgba(0,0,0,0)" ? "#FFFFFF" : this.background;
            cfu.option[cid].canvas2d = this.type2d;
            cfu.option[cid].pixelRatio = this.pixel;
            cfu.option[cid].animation = this.animation;
            cfu.option[cid].width = data.width * this.pixel;
            cfu.option[cid].height = data.height * this.pixel;
            cfu.option[cid].onzoom = this.onzoom;
            cfu.option[cid].ontap = this.ontap;
            cfu.option[cid].ontouch = this.ontouch;
            cfu.option[cid].onmouse = this.openmouse;
            cfu.option[cid].onmovetip = this.onmovetip;
            cfu.option[cid].tooltipShow = this.tooltipShow;
            cfu.option[cid].tooltipFormat = this.tooltipFormat;
            cfu.option[cid].tooltipCustom = this.tooltipCustom;
            cfu.option[cid].inScrollView = this.inScrollView;
            cfu.option[cid].lastDrawTime = this.lastDrawTime;
            cfu.option[cid].tapLegend = this.tapLegend;
          }
          if (this.inH5 || this.inApp) {
            if (this.echarts == true) {
              cfe.option[cid].ontap = this.ontap;
              cfe.option[cid].onmouse = this.openmouse;
              cfe.option[cid].tooltipShow = this.tooltipShow;
              cfe.option[cid].tooltipFormat = this.tooltipFormat;
              cfe.option[cid].tooltipCustom = this.tooltipCustom;
              cfe.option[cid].lastDrawTime = this.lastDrawTime;
              this.echartsOpts = deepCloneAssign({}, cfe.option[cid]);
            } else {
              cfu.option[cid].rotateLock = cfu.option[cid].rotate;
              this.uchartsOpts = deepCloneAssign({}, cfu.option[cid]);
            }
          } else {
            cfu.option[cid] = formatterAssign(cfu.option[cid], cfu.formatter);
            this.mixinDatacomErrorMessage = null;
            this.mixinDatacomLoading = false;
            this.showchart = true;
            this.$nextTick(() => {
              if (this.type2d === true) {
                const query = createSelectorQuery().in(this);
                query.select("#" + cid).fields({ node: true, size: true }).exec((res) => {
                  if (res[0]) {
                    const canvas = res[0].node;
                    const ctx = canvas.getContext("2d");
                    cfu.option[cid].context = ctx;
                    cfu.option[cid].rotateLock = cfu.option[cid].rotate;
                    if (cfu.instance[cid] && cfu.option[cid] && cfu.option[cid].update === true) {
                      this._updataUChart(cid);
                    } else {
                      canvas.width = data.width * this.pixel;
                      canvas.height = data.height * this.pixel;
                      canvas._width = data.width * this.pixel;
                      canvas._height = data.height * this.pixel;
                      setTimeout(() => {
                        cfu.option[cid].context.restore();
                        cfu.option[cid].context.save();
                        this._newChart(cid);
                      }, 100);
                    }
                  } else {
                    this.showchart = false;
                    this.mixinDatacomErrorMessage = "参数错误：开启2d模式后，未获取到dom节点，canvas-id:" + cid;
                  }
                });
              } else {
                if (this.inAli) {
                  cfu.option[cid].rotateLock = cfu.option[cid].rotate;
                }
                cfu.option[cid].context = createCanvasContext(cid, this);
                if (cfu.instance[cid] && cfu.option[cid] && cfu.option[cid].update === true) {
                  this._updataUChart(cid);
                } else {
                  setTimeout(() => {
                    cfu.option[cid].context.restore();
                    cfu.option[cid].context.save();
                    this._newChart(cid);
                  }, 100);
                }
              }
            });
          }
        } else {
          this.mixinDatacomLoading = false;
          this.showchart = false;
          if (this.reshow == true) {
            this.mixinDatacomErrorMessage = "布局错误：未获取到父元素宽高尺寸！canvas-id:" + cid;
          }
        }
      }).exec();
    },
    saveImage() {
      canvasToTempFilePath(
        {
          canvasId: this.cid,
          success: (res) => {
            var a2 = document.createElement("a");
            a2.href = res.tempFilePath;
            a2.download = this.cid;
            a2.target = "_blank";
            a2.click();
          }
        },
        this
      );
    },
    getImage() {
      if (this.type2d == false) {
        canvasToTempFilePath(
          {
            canvasId: this.cid,
            success: (res) => {
              this.emitMsg({
                name: "getImage",
                params: { type: "getImage", base64: res.tempFilePath }
              });
            }
          },
          this
        );
      } else {
        const query = createSelectorQuery().in(this);
        query.select("#" + this.cid).fields({ node: true, size: true }).exec((res) => {
          if (res[0]) {
            const canvas = res[0].node;
            this.emitMsg({
              name: "getImage",
              params: {
                type: "getImage",
                base64: canvas.toDataURL("image/png")
              }
            });
          }
        });
      }
    },
    _error(e) {
      this.mixinDatacomErrorMessage = e.detail.errMsg;
    },
    emitMsg(msg) {
      this.$emit(msg.name, msg.params);
    },
    getRenderType() {
      if (this.echarts === true && this.mixinDatacomLoading === false) {
        this.beforeInit();
      }
    },
    toJSON() {
      return this;
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_QiunLoading = resolveComponent("QiunLoading");
  const _component_v_uni_view = index$h;
  const _component_QiunError = resolveComponent("QiunError");
  const _component_v_uni_canvas = index$w;
  return openBlock(), createBlock(_component_v_uni_view, {
    class: "chartsview",
    id: "ChartBoxId" + $data.cid
  }, {
    default: withCtx(() => [
      _ctx.mixinDatacomLoading ? (openBlock(), createBlock(_component_v_uni_view, { key: 0 }, {
        default: withCtx(() => [
          createVNode(_component_QiunLoading, { loadingType: $props.loadingType }, null, 8, ["loadingType"])
        ]),
        _: 1
      })) : createCommentVNode("", true),
      _ctx.mixinDatacomErrorMessage && $props.errorShow ? (openBlock(), createBlock(_component_v_uni_view, {
        key: 1,
        onClick: $options.reloading
      }, {
        default: withCtx(() => [
          createVNode(_component_QiunError, { errorMessage: $props.errorMessage }, null, 8, ["errorMessage"])
        ]),
        _: 1
      }, 8, ["onClick"])) : createCommentVNode("", true),
      $data.echarts ? withDirectives((openBlock(), createBlock(_component_v_uni_view, {
        key: 2,
        style: normalizeStyle([{ background: $props.background }, { "width": "100%", "height": "100%" }]),
        "data-directory": $props.directory,
        id: "EC" + $data.cid,
        prop: $data.echartsOpts,
        "change:prop": _ctx.rdcharts.ecinit,
        resize: $data.echartsResize,
        "change:resize": _ctx.rdcharts.ecresize
      }, null, 8, ["style", "data-directory", "id", "prop", "change:prop", "resize", "change:resize"])), [
        [vShow, $data.showchart]
      ]) : (openBlock(), createBlock(_component_v_uni_view, {
        key: 3,
        onClick: _ctx.rdcharts.tap,
        onMousemove: _ctx.rdcharts.mouseMove,
        onMousedown: _ctx.rdcharts.mouseDown,
        onMouseup: _ctx.rdcharts.mouseUp,
        onTouchstart: _ctx.rdcharts.touchStart,
        onTouchmove: _ctx.rdcharts.touchMove,
        onTouchend: _ctx.rdcharts.touchEnd,
        id: "UC" + $data.cid,
        prop: $data.uchartsOpts,
        "change:prop": _ctx.rdcharts.ucinit
      }, {
        default: withCtx(() => [
          withDirectives(createVNode(_component_v_uni_canvas, {
            id: $data.cid,
            canvasId: $data.cid,
            style: normalizeStyle({
              width: $data.cWidth + "px",
              height: $data.cHeight + "px",
              background: $props.background
            }),
            "disable-scroll": $props.disableScroll,
            onError: $options._error
          }, null, 8, ["id", "canvasId", "style", "disable-scroll", "onError"]), [
            [vShow, $data.showchart]
          ])
        ]),
        _: 1
      }, 8, ["onClick", "onMousemove", "onMousedown", "onMouseup", "onTouchstart", "onTouchmove", "onTouchend", "id", "prop", "change:prop"]))
    ]),
    _: 1
  }, 8, ["id"]);
}
if (typeof block0 === "function")
  block0(_sfc_main$1);
const QiunDataCharts = /* @__PURE__ */ _export_sfc(_sfc_main$1, [["render", _sfc_render], ["__scopeId", "data-v-6ae9732c"]]);
const props = {
  type: "column",
  options: null,
  opts: null
};
const _sfc_main = /* @__PURE__ */ defineComponent({
  __name: "index",
  props: mergeDefaults({
    type: null,
    options: null,
    opts: null
  }, {
    ...props
  }),
  emits: [
    "getIndex",
    "getImage",
    "complete",
    "error",
    "getTouchStart",
    "getTouchMove",
    "getTouchEnd",
    "scrollLeft",
    "scrollRight",
    "getHighlight"
  ],
  setup(__props, { emit }) {
    const attrs = useAttrs();
    function getIndex(e) {
      emit("getIndex", e);
    }
    function getImage(e) {
      emit("getImage", e);
    }
    function complete(e) {
      emit("complete", e);
    }
    function error(e) {
      emit("error", e);
    }
    function getTouchStart(e) {
      emit("getTouchStart", e);
    }
    function getTouchMove(e) {
      emit("getTouchMove", e);
    }
    function getTouchEnd(e) {
      emit("getTouchEnd", e);
    }
    function scrollLeft(e) {
      emit("scrollLeft", e);
    }
    function scrollRight(e) {
      emit("scrollRight", e);
    }
    function getHighlight(e) {
      emit("getHighlight", e);
    }
    return (_ctx, _cache) => {
      return openBlock(), createBlock(QiunDataCharts, mergeProps(unref(attrs), {
        type: __props.type,
        opts: __props.options || __props.opts,
        onGetIndex: getIndex,
        onGetImage: getImage,
        onComplete: complete,
        onError: error,
        onGetTouchStart: getTouchStart,
        onGetTouchEnd: getTouchEnd,
        onGetTouchMove: getTouchMove,
        onGetHighlight: getHighlight,
        onScrollLeft: scrollLeft,
        onScrollRight: scrollRight
      }), null, 16, ["type", "opts"]);
    };
  }
});
export {
  _sfc_main as default
};
