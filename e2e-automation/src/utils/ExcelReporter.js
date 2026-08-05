const ExcelJS = require('exceljs');
const path = require('path');

class ExcelReporter {
    static async generateReport(data) {
        const workbook = new ExcelJS.Workbook();

        const summary = workbook.addWorksheet('Summary');
        summary.columns = [{ header: 'Metric', key: 'metric' }, { header: 'Value', key: 'value' }];
        summary.addRow({ metric: 'Total Tests', value: data.total });
        summary.addRow({ metric: 'Passed', value: data.passed });
        summary.addRow({ metric: 'Failed', value: data.failed });

        const testCases = workbook.addWorksheet('Test Cases');
        testCases.columns = [
            { header: 'ID', key: 'id' },
            { header: 'Name', key: 'name' },
            { header: 'Status', key: 'status' },
            { header: 'Duration (ms)', key: 'duration' }
        ];
        data.results.forEach(res => testCases.addRow(res));

        const failedTests = workbook.addWorksheet('Failed Tests');
        failedTests.columns = [
            { header: 'Test Name', key: 'name' },
            { header: 'Error Message', key: 'error' }
        ];
        data.results.filter(r => r.status === 'failed').forEach(res => failedTests.addRow(res));

        const logs = workbook.addWorksheet('Execution Logs');
        logs.columns = [{ header: 'Timestamp', key: 'time' }, { header: 'Message', key: 'msg' }];
        // In a real scenario, you'd pull this from a global log buffer

        const reportPath = path.join(process.cwd(), 'ExecutionReport.xlsx');
        await workbook.xlsx.writeFile(reportPath);
        return reportPath;
    }
}

module.exports = ExcelReporter;
