package com.corebanking.fileexport;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface FileExportJobRepository extends JpaRepository<FileExportJob, UUID> {
}
