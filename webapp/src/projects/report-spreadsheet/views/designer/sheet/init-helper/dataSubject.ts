import { queryDataSubjectTree } from "../../apis";

export async function syncSubjectName(workbook) {
  const custom = workbook.getCustomMetadata();
  const dataSubject = custom?.dataSubject;
  if (dataSubject) {
    const { data } = await queryDataSubjectTree();
    dataSubject.forEach((item) => {
      const subject = findSubject(data, item.id);
      if (subject) {
        item.subjectName = subject?.subjectName;
      }
    });
    workbook.setCustomMetadata({
      ...custom,
      dataSubject,
    });
  }
}

function findSubject(tree, subjectId) {
  let res;
  for (const item of tree) {
    res = item.subjectList.find((s) => s.id == subjectId);
    if (res) {
      return res;
    } else {
      res = findSubject(item.groupList, subjectId);
      if (res) {
        return res;
      }
    }
  }
  return null;
}
