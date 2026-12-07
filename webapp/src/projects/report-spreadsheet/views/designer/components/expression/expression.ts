import { codeGenerator } from "@szkingdom.koca/lowcode-engine";
import { isObject } from "./utils";
import { reactive } from "vue";
import { useI18n } from "@szkingdom.koca/template/hooks";

let prettier;
const { postprocessor } = codeGenerator;

interface ExpressionOption {
  showDataSubject: Boolean; // 是否展示数据主题,默认false
  contextScope?: number; // 上下文参数范围，1，2, 3
}

export class Expression {
  private __visible = false;
  public expr = "";
  public promise: any = {
    resolve: null,
    reject: null,
  };
  private oldData;

  public dataSubject = false;
  public scope = 3;

  public node;
  public status = "success";

  constructor() {}

  get visible() {
    return this.__visible;
  }

  set visible(value) {
    this.__visible = value;
  }

  show(value, options?: ExpressionOption) {
    this.__visible = true;
    this.oldData = value;
    this.expr = value || "";
    this.dataSubject = !!options?.showDataSubject;
    this.scope = options?.contextScope || 3;
    return new Promise<string>((resolve, reject) => {
      this.promise = {
        resolve,
        reject,
      };
    });
  }

  bind() {
    this.promise.resolve?.(this.expr);
    this.visible = false;
  }

  close() {
    this.promise.reject?.();
    this.visible = false;
  }

  async formatter(expr) {
    const r = await this._valid(expr);
    this.status = r.type;
    return r;
  }
  async _valid(expr) {
    const { t } = useI18n();
    if (!prettier) {
      prettier = postprocessor.prettier();
    }

    try {
      if (expr == "" || expr == undefined) {
        return { type: "success", msg: t("expression.formatSuccess") };
      }
      let expr1 = expr;
      const isObj = isObject(expr);
      if (isObj) {
        // 如果是对象，必须修改为赋值表达式才能校验通过
        expr1 = "const aaa = " + expr;
      }

      let formatterExpr = await prettier(expr1, "js", {}, { semi: false });
      formatterExpr = formatterExpr.trim().replace(/^;/, "");
      if (isObj) {
        formatterExpr = formatterExpr.replace(/^(const aaa = )/, "");
      }
      this.expr = formatterExpr;
      return {
        type: "success",
        msg: t("expression.formatSuccess"),
      };
    } catch (e) {
      return {
        type: "error",
        msg: t("expression.formatFaild"),
      };
    }
  }
}

const expressionKey = Symbol("$Expr");

export function provideExpression() {
  provide(expressionKey, reactive(new Expression()));
}

export function useExpression() {
  return inject<Expression>(expressionKey);
}
