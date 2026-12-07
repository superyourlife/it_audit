importScripts("standalone.js");
importScripts("parser-postcss.js");
importScripts("parser-html.js");
importScripts("parser-typescript.js");
importScripts("parser-babel.js");
importScripts("../comlink.min.js");

var nextTick = function () {
  return typeof setImmediate !== "undefined" ? setImmediate : setTimeout;
};
var Prettier = {
  parsers: ["css", "scss", "less", "json", "html", "vue"],
  _initialized: false,
  _ready: function () {
    Prettier._initialized = true;
    Prettier._compileNext();
  },
  _compileNext: function () {
    if (!Prettier._compileQueue.length) {
      return;
    }
    var args = Prettier._compileQueue.shift();
    Prettier.codePrettier.apply(Prettier, args);
  },
  _compileQueue: [],
  codePrettier: async function (content, fileType, options, callback) {
    var done = function done(result) {
      nextTick(Prettier._compileNext);
      callback(result);
    };

    if (!Prettier._initialized) {
      Prettier._compileQueue.push([content, fileType, options, callback]);
      return;
    }

    try {
      var formatted = await Prettier.coreFormat(content, fileType, options);
      done({
        status: 0,
        content: formatted,
      });
    } catch (e) {
      done({
        status: 99,
        message: e.message,
        error: e,
      });
    }
  },
  coreFormat: async function (content, fileType, options) {
    var { customFileTypeParser = {} } = options;

    let parser;
    if (fileType === "js" || fileType === "jsx") {
      parser = "babel";
    } else if (Prettier.parsers.indexOf(fileType) >= 0) {
      parser = fileType;
    } else if (customFileTypeParser[fileType]) {
      parser = customFileTypeParser[fileType];
    } else {
      return content;
    }

    var formatted = await prettier.format(content, {
      parser,
      plugins: prettierPlugins,
      ...options,
    });
    return formatted;
  },
};
setTimeout(Prettier._ready);

Comlink.expose(Prettier);
