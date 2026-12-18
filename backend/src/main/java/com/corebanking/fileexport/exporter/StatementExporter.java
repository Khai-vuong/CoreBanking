package com.corebanking.fileexport.exporter;

import com.corebanking.fileexport.StatementExportData;

public interface StatementExporter {
    byte[] export(StatementExportData data);

    String contentType();

    String extension();
}
