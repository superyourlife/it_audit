import { defineComponent } from "vue";
import dayjs from "dayjs";
import "./index.scss";
import { IKocaPageHeader } from "/@/projects/report-spreadsheet/types/page";

export default defineComponent({
  props: {
    config: {
      type: Object as PropType<IKocaPageHeader>,
      default: () => ({ enable: false, height: 0 }),
    },
  },
  setup(props) {
    const styleProcess = (s) => {
      const { ff, fs, bl, ...rest } = s;
      return {
        ...rest,
        fontSize: `${fs}px`,
        fontFamily: ff,
        whiteSpace: "pre",
        fontWeight: bl ? "bold" : "normal",
      };
    };

    const renderItem = ({ type, s, v, f }) => {
      const formatStyle = styleProcess(s);
      if (type === "date" || type === "time") {
        // 传给后端的需要是 yyyy-MM-dd HH:mm:ss 格式，前端dayjs需要 YYYY-MM-DD
        // https://github.com/iamkun/dayjs/issues/2616
        const dayjsFormat = v.replace(/yyyy/, "YYYY").replace(/dd/, "DD");
        return <span style={formatStyle}>{dayjs().format(dayjsFormat)}</span>;
      }
      if (type === "br") {
        return null;
      }
      if (type === "cur_page") {
        return <span style={formatStyle}>1</span>;
      }
      if (type === "total_page") {
        return <span style={formatStyle}>100</span>;
      }
      if (type === "formula") {
        return <span style={formatStyle}>[{f || ""}]</span>;
      }
      return <span style={formatStyle}>{v || ""}</span>;
    };
    const renderList = (list: any[] = []) => {
      const r: any[] = [];
      let i = 0;
      let j = 0;
      while (i < list.length) {
        if (list[i].type === "br") {
          if (i === j) {
            r.push([]);
          } else {
            r.push(list.slice(j, i));
          }
          j = i + 1;
        }
        i++;
      }
      if (j < i) {
        r.push(list.slice(j, i));
      }
      return r.map((subArray) => {
        if (!subArray.length) {
          return <div style="height: 1em; white-space: nowrap;"></div>;
        }
        return <div style="white-space: nowrap;">{subArray.map(renderItem)}</div>;
      });
    };

    return () => {
      return (
        <div class="rs-page-header-renderer" style={{ height: `${props.config.height}px` }}>
          <div class="left">{renderList(props.config.left?.elements)}</div>
          <div class="center">{renderList(props.config.center?.elements)}</div>
          <div class="right">{renderList(props.config.right?.elements)}</div>
        </div>
      );
    };
  },
});
