import type { ICommand, IAccessor } from "@univerjs/core";
import { CommandType, ICommandService } from "@univerjs/core";
import { SetOnceFormatPainterCommand } from "@univerjs/sheets-ui";

export const OnceFormatOperation: ICommand = {
  id: "report-menu.operation.once-format",
  type: CommandType.OPERATION,
  handler: async (accessor: IAccessor) => {
    const commandService = accessor.get(ICommandService);
    commandService.executeCommand(SetOnceFormatPainterCommand.id);
    return true;
  },
};
