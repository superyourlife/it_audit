export interface InputContent {
  type: "text" | "binary";
}

export interface TextInputContent extends InputContent {
  type: "text";
  text: string;
}

export interface BinaryInputContent extends InputContent {
  type: "binary";
  mimeType: string;
  id?: string;
  url?: string;
  data?: string;
  fileName?: string;
}

export interface BaseMessage<TContent = string> {
  id?: string;
  role: "user" | "assistant" | "system";
  content?: TContent;
  name?: string;
  createdAt?: string;
}

export interface UserMessage extends BaseMessage<string | InputContent[]> {
  role: "user";
  content: string | InputContent[];
}

export interface AssistantMessage extends BaseMessage<string> {
  role: "assistant";
  content?: string;
  [key: string]: any;
}

export interface SystemMessage extends BaseMessage<string> {
  role: "system";
  content: string;
}
