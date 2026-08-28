package com.squad13.apimonolito.services.editor;

import com.squad13.apimonolito.exceptions.exceptions.InvalidStageException;
import com.squad13.apimonolito.exceptions.exceptions.ResourceNotFoundException;
import com.squad13.apimonolito.models.editor.mongo.EspecificacaoDoc;
import com.squad13.apimonolito.models.editor.mongo.ItemDocElement;
import com.squad13.apimonolito.models.editor.relational.Empreendimento;
import com.squad13.apimonolito.models.revision.mongo.EspecificacaoRevDocElement;
import com.squad13.apimonolito.models.revision.relational.Revisao;
import com.squad13.apimonolito.models.revision.structures.RevDocElement;
import com.squad13.apimonolito.mongo.editor.EspecificacaoDocRepository;
import com.squad13.apimonolito.mongo.revision.EspecificacaoRevDocElementRepository;
import com.squad13.apimonolito.repository.editor.EmpreendimentoRepository;
import com.squad13.apimonolito.repository.revision.RevisaoRepository;
import com.squad13.apimonolito.util.enums.DocElementEnum;
import com.squad13.apimonolito.util.enums.EmpStatusEnum;
import com.squad13.apimonolito.util.enums.RevDocElementEnum;
import com.squad13.apimonolito.util.enums.RevisaoStatusEnum;
import com.squad13.apimonolito.util.search.DocumentSearch;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmpreendimentoBlockerTest {

    @Mock
    private EmpreendimentoRepository empRepository;
    @Mock
    private EspecificacaoDocRepository specRepository;
    @Mock
    private DocumentSearch docSearch;
    @Mock
    private RevisaoRepository revisaoRepository;
    @Mock
    private EspecificacaoRevDocElementRepository especificacaoRevDocElementRepository;

    private EmpreendimentoBlocker blocker;

    @BeforeEach
    void setUp() {
        blocker = new EmpreendimentoBlocker(
                empRepository, specRepository, docSearch, revisaoRepository, especificacaoRevDocElementRepository);
    }

    private Empreendimento empreendimento(EmpStatusEnum status) {
        Empreendimento emp = new Empreendimento();
        emp.setId(1L);
        emp.setStatus(status);
        return emp;
    }

    private EspecificacaoDoc especificacao(Long empId) {
        EspecificacaoDoc spec = new EspecificacaoDoc();
        spec.setId(new ObjectId());
        spec.setEmpreendimentoId(empId);
        return spec;
    }

    @Test
    void editingStage_shouldThrowWhenEmpreendimentoNotFound() {
        when(empRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> blocker.editingStage(99L));
    }

    @Test
    void editingStage_shouldThrowWhenStatusNotElaboracao() {
        when(empRepository.findById(1L)).thenReturn(Optional.of(empreendimento(EmpStatusEnum.SUSPENSO)));

        assertThrows(InvalidStageException.class, () -> blocker.editingStage(1L));
    }

    @Test
    void editingStage_shouldReturnTrueWhenElaboracao() {
        when(empRepository.findById(1L)).thenReturn(Optional.of(empreendimento(EmpStatusEnum.ELABORACAO)));

        assertTrue(blocker.editingStage(1L));
    }

    @Test
    void editingStage_withSpecId_shouldThrowWhenSpecNotFound() {
        ObjectId specId = new ObjectId();
        when(specRepository.findById(specId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> blocker.editingStage(specId));
    }

    @Test
    void editingStage_withSpecId_shouldDelegateToEmpStage() {
        ObjectId specId = new ObjectId();
        when(specRepository.findById(specId)).thenReturn(Optional.of(especificacao(1L)));
        when(empRepository.findById(1L)).thenReturn(Optional.of(empreendimento(EmpStatusEnum.ELABORACAO)));

        assertTrue(blocker.editingStage(specId));
    }

    @Test
    void editingStage_withSpecId_shouldThrowWhenEmpNotElaboracao() {
        ObjectId specId = new ObjectId();
        when(specRepository.findById(specId)).thenReturn(Optional.of(especificacao(1L)));
        when(empRepository.findById(1L)).thenReturn(Optional.of(empreendimento(EmpStatusEnum.CANCELADO)));

        assertThrows(InvalidStageException.class, () -> blocker.editingStage(specId));
    }

    @Test
    void editingStage_withDocType_shouldResolveSpecViaDocAndCheckStage() {
        ObjectId docId = new ObjectId();
        ObjectId specId = new ObjectId();

        ItemDocElement doc = new ItemDocElement();
        doc.setId(docId);
        doc.setEspecificacaoId(specId);

        when(docSearch.findInDocument(docId, ItemDocElement.class)).thenReturn(doc);
        when(specRepository.findById(specId)).thenReturn(Optional.of(especificacao(1L)));
        when(empRepository.findById(1L)).thenReturn(Optional.of(empreendimento(EmpStatusEnum.ELABORACAO)));

        assertTrue(blocker.editingStage(docId, DocElementEnum.ITEM));
    }

    @Test
    void revisionStage_shouldThrowWhenRevisaoNotFound() {
        when(revisaoRepository.findById(9L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> blocker.revisionStage(9L));
    }

    @Test
    void revisionStage_shouldThrowWhenStatusNotIniciada() {
        Revisao rev = new Revisao();
        rev.setStatus(RevisaoStatusEnum.PENDENTE);
        when(revisaoRepository.findById(9L)).thenReturn(Optional.of(rev));

        assertThrows(InvalidStageException.class, () -> blocker.revisionStage(9L));
    }

    @Test
    void revisionStage_shouldReturnTrueWhenIniciada() {
        Revisao rev = new Revisao();
        rev.setStatus(RevisaoStatusEnum.INICIADA);
        when(revisaoRepository.findById(9L)).thenReturn(Optional.of(rev));

        assertTrue(blocker.revisionStage(9L));
    }

    @Test
    void revisionStage_withRevDocId_shouldThrowWhenRevDocNotFound() {
        ObjectId revDocId = new ObjectId();
        when(especificacaoRevDocElementRepository.findById(revDocId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> blocker.revisionStage(revDocId));
    }

    @Test
    void revisionStage_withRevDocId_shouldDelegateToRevisionStage() {
        ObjectId revDocId = new ObjectId();
        EspecificacaoRevDocElement revDoc = new EspecificacaoRevDocElement();
        revDoc.setId(revDocId);
        revDoc.setRevisionId(9L);

        Revisao rev = new Revisao();
        rev.setStatus(RevisaoStatusEnum.INICIADA);

        when(especificacaoRevDocElementRepository.findById(revDocId)).thenReturn(Optional.of(revDoc));
        when(revisaoRepository.findById(9L)).thenReturn(Optional.of(rev));

        assertTrue(blocker.revisionStage(revDocId));
    }

    @Test
    void revisionStage_withDocType_shouldResolveRevisionViaDoc() {
        ObjectId docId = new ObjectId();
        EspecificacaoRevDocElement revDoc = new EspecificacaoRevDocElement();
        revDoc.setId(docId);
        revDoc.setRevisionId(9L);

        Revisao rev = new Revisao();
        rev.setStatus(RevisaoStatusEnum.INICIADA);

        when(docSearch.findInDocument(docId, EspecificacaoRevDocElement.class)).thenReturn(revDoc);
        when(revisaoRepository.findById(9L)).thenReturn(Optional.of(rev));

        assertTrue(blocker.revisionStage(docId, RevDocElementEnum.ESPECIFICACAO));
    }

    @Test
    void pendingRevisionStage_shouldThrowWhenStatusNotPendente() {
        Revisao rev = new Revisao();
        rev.setStatus(RevisaoStatusEnum.INICIADA);
        when(revisaoRepository.findById(9L)).thenReturn(Optional.of(rev));

        assertThrows(InvalidStageException.class, () -> blocker.pendingRevisionStage(9L));
    }

    @Test
    void pendingRevisionStage_shouldReturnTrueWhenPendente() {
        Revisao rev = new Revisao();
        rev.setStatus(RevisaoStatusEnum.PENDENTE);
        when(revisaoRepository.findById(9L)).thenReturn(Optional.of(rev));

        assertTrue(blocker.pendingRevisionStage(9L));
    }
}
