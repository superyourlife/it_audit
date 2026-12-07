
    if (!window["lc-load-deps"]) {
      window["lc-load-deps"] = {}
    }

    function isCSSUrl(url) {
      return /.css$/.test(url);
    }
    async function injectLib(libs = {}) {
      const depsPendings = window["lc-load-deps"];

      let fetchDeps = [];
      for (const key in libs || {}) {
        const lib = libs[key];
        const { urls, name } = lib;
        if (!window[name] && !depsPendings[name]) {
          depsPendings[key] = true;

          fetchDeps = fetchDeps.concat(
            urls.map((url) => {
              return new Promise((resolve, reject) => {
                loadUrl(url, (err) => {
                  if (!err) {
                    resolve(true);
                  } else {
                    reject(err);
                  }
                  delete depsPendings[key];
                });
              });
            })
          );
        }
      }

      if (fetchDeps.length) {
        await Promise.allSettled(fetchDeps);
      }
      !function(t,Y){"object"==typeof exports&&"undefined"!=typeof module?module.exports=Y(require("dayjs")):"function"==typeof define&&define.amd?define(["dayjs"],Y):(t="undefined"!=typeof globalThis?globalThis:t||self).LowcodeBundle=Y(t.dayjs)}(this,(function(t){"use strict";return{getTimes:t=>[parseInt(t/1e3/60/60/24),parseInt(t/1e3/60/60%24),parseInt(t/1e3/60%60),parseInt(t/1e3%60)],getWeek:(Y,a="YYYYMMDD",e="星期")=>e+["日","一","二","三","四","五","六"][t(Y,a).day()],fmtTime:(Y,a="YYYY-MM-DD")=>t(Y).format(a),changeFormat:(Y,a="YYYYMMDD",e="YYYY-MM-DD")=>Y&&""!=Y.trim()?t(Y,a).format(e):"",fmtDate(Y,a="-"){if(!Y)return"--";return"CN"===a?t(Y).format("YYYY年MM月DD日"):t(Y).format("YYYY-MM-DD")},fmtMonthDate(t,Y){if(!t)return"--";let a,e,r;if(isNaN(t)&&!isNaN(Date.parse(t)))t.getFullYear(),e=t.getMonth()+1+"",1===e.length&&(e="0"+e),r=t.getDate()+"",1===r.length&&(r="0"+r);else{if(a=t.toString(),!/^\d{8}$/.test(a))return"--";a.substring(0,4),e=a.substring(4,6),r=a.substring(6,8)}return"CN"===Y?a=e+"月"+r+"日":(void 0!==Y&&null!=Y||(Y="-"),a=e+Y+r),a},fmtTodayYMD:(Y="YYYY年MM月DD日")=>t().format(Y),fmtTodayMD:(Y="MM月DD日")=>t().format(Y),fmtYesterdayYMD:(Y="YYYY年MM月DD日")=>t().subtract(1,"day").format(Y),fmtdateRangesYMD:(Y=30,a="YYYY年MM月DD日")=>t().subtract(Y,"day").format(a),fmtYesterdayMD:(Y="MM月DD日")=>t().subtract(1,"day").format(Y),fmtTomorrowYMD:(Y="YYYY年MM月DD日")=>t().add(1,"day").format(Y),fmtTomorrowMD:(Y="MM月DD日")=>t().add(1,"day").format(Y),fmtLastMonthYMD:(Y="YYYY年MM月DD日")=>t().subtract(1,"month").format(Y),fmtLastThreeMonthYMD:(Y="YYYY年MM月DD日")=>t().subtract(3,"month").format(Y),fmtLastSixMonthYMD:(Y="YYYY年MM月DD日")=>t().subtract(6,"month").format(Y),fmtLastNMonthYMD:(Y=1,a="YYYY年MM月DD日")=>t().subtract(Y,"month").format(a),fmtLastYearYMD:(Y="YYYY年MM月DD日")=>t().subtract(1,"year").format(Y),addYear:(Y=-1)=>t().add(Y,"year").valueOf(),addTimeYMD:(Y=1,a="month",e="YYYYMMDD",r="")=>r?t(r).add(Y,a).format(e):t().add(Y,a).format(e)}}));

      // 触发事件，通知脚本执行完成
      document.dispatchEvent(new CustomEvent("lc-bundle-loaded"));
    }
    function loadUrl(url, callback) {
      const isCss = isCSSUrl(url);

      let dom;
      if (isCss) {
        dom = document.createElement("link");
        dom.rel = "stylesheet";
        dom.href = url;
      } else {
        dom = document.createElement("script");
        dom.src = url;
      }
      if (callback) {
        dom.onload = dom.onreadystatechange = (v) => {
          callback(null);
        };
        dom.onerror = (e) => {
          callback(new Error(url));
        };
      }
      document.head.appendChild(dom);
    }

    injectLib({
  "dayjs": {
    "name": "dayjs",
    "urls": [
      "https://www.unpkg.com/dayjs@1.11.11/dayjs.min.js"
    ]
  }
});
    