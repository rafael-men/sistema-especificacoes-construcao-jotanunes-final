package com.squad13.apimonolito.services.editor;

import com.squad13.apimonolito.models.catalog.Ambiente;
import com.squad13.apimonolito.models.catalog.ItemDesc;
import com.squad13.apimonolito.models.catalog.ItemType;
import com.squad13.apimonolito.models.catalog.Marca;
import com.squad13.apimonolito.models.catalog.Material;
import com.squad13.apimonolito.models.editor.mongo.AmbienteDocElement;
import com.squad13.apimonolito.models.editor.mongo.ItemDocElement;
import com.squad13.apimonolito.models.editor.mongo.MarcaDocElement;
import com.squad13.apimonolito.models.editor.mongo.MaterialDocElement;
import com.squad13.apimonolito.util.enums.DocElementEnum;
import com.squad13.apimonolito.util.enums.LocalEnum;
import com.squad13.apimonolito.util.search.CatalogSearch;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SynchronizationServiceTest {

    @Mock
    private CatalogSearch catalogSearch;

    @InjectMocks
    private SynchronizationService syncService;

    @Test
    void inSync_shouldReturnFalseWhenCatalogEntityNotFound() {
        AmbienteDocElement doc = new AmbienteDocElement();
        doc.setCatalogId(10L);

        when(catalogSearch.findInCatalog(eq(10L), eq(Ambiente.class))).thenReturn(null);

        assertFalse(syncService.inSync(doc, DocElementEnum.AMBIENTE));
    }

    @Test
    void inSync_ambiente_shouldReturnTrueWhenNameAndLocalMatch() {
        Ambiente catalog = new Ambiente();
        catalog.setName("Cozinha");
        catalog.setLocal(LocalEnum.AREA_COMUM);

        AmbienteDocElement doc = new AmbienteDocElement();
        doc.setCatalogId(1L);
        doc.setName("cozinha");
        doc.setLocal(LocalEnum.AREA_COMUM);

        when(catalogSearch.findInCatalog(eq(1L), eq(Ambiente.class))).thenReturn(catalog);

        assertTrue(syncService.inSync(doc, DocElementEnum.AMBIENTE));
    }

    @Test
    void inSync_ambiente_shouldReturnFalseWhenLocalDiffers() {
        Ambiente catalog = new Ambiente();
        catalog.setName("Cozinha");
        catalog.setLocal(LocalEnum.AREA_COMUM);

        AmbienteDocElement doc = new AmbienteDocElement();
        doc.setCatalogId(1L);
        doc.setName("Cozinha");
        doc.setLocal(LocalEnum.UNIDADES_PRIVATIVAS);

        when(catalogSearch.findInCatalog(eq(1L), eq(Ambiente.class))).thenReturn(catalog);

        assertFalse(syncService.inSync(doc, DocElementEnum.AMBIENTE));
    }

    @Test
    void inSync_item_shouldReturnTrueWhenAllFieldsMatch() {
        ItemType type = new ItemType();
        type.setId(5L);
        type.setName("Porta");

        ItemDesc catalog = new ItemDesc();
        catalog.setName("Porta de Ferro");
        catalog.setDesc("Descrição");
        catalog.setType(type);

        ItemDocElement doc = new ItemDocElement();
        doc.setCatalogId(2L);
        doc.setName("porta de ferro");
        doc.setDesc("Descrição");
        doc.setTypeId(5L);
        doc.setType("porta");

        when(catalogSearch.findInCatalog(eq(2L), eq(ItemDesc.class))).thenReturn(catalog);

        assertTrue(syncService.inSync(doc, DocElementEnum.ITEM));
    }

    @Test
    void inSync_item_shouldReturnFalseWhenTypeDiffers() {
        ItemType type = new ItemType();
        type.setId(5L);
        type.setName("Porta");

        ItemDesc catalog = new ItemDesc();
        catalog.setName("Porta de Ferro");
        catalog.setDesc("Descrição");
        catalog.setType(type);

        ItemDocElement doc = new ItemDocElement();
        doc.setCatalogId(2L);
        doc.setName("Porta de Ferro");
        doc.setDesc("Descrição");
        doc.setTypeId(5L);
        doc.setType("JANELA");

        when(catalogSearch.findInCatalog(eq(2L), eq(ItemDesc.class))).thenReturn(catalog);

        assertFalse(syncService.inSync(doc, DocElementEnum.ITEM));
    }

    @Test
    void inSync_item_shouldReturnFalseWhenDescDiffers() {
        ItemType type = new ItemType();
        type.setId(5L);
        type.setName("Porta");

        ItemDesc catalog = new ItemDesc();
        catalog.setName("Porta de Ferro");
        catalog.setDesc("Descrição A");
        catalog.setType(type);

        ItemDocElement doc = new ItemDocElement();
        doc.setCatalogId(2L);
        doc.setName("Porta de Ferro");
        doc.setDesc("Descrição B");
        doc.setTypeId(5L);
        doc.setType("Porta");

        when(catalogSearch.findInCatalog(eq(2L), eq(ItemDesc.class))).thenReturn(catalog);

        assertFalse(syncService.inSync(doc, DocElementEnum.ITEM));
    }

    @Test
    void inSync_material_shouldReturnTrueWhenNameMatchesIgnoringCase() {
        Material catalog = new Material();
        catalog.setName("Concreto");

        MaterialDocElement doc = new MaterialDocElement();
        doc.setCatalogId(3L);
        doc.setName("concreto");

        when(catalogSearch.findInCatalog(eq(3L), eq(Material.class))).thenReturn(catalog);

        assertTrue(syncService.inSync(doc, DocElementEnum.MATERIAL));
    }

    @Test
    void inSync_material_shouldReturnFalseWhenNameDiffers() {
        Material catalog = new Material();
        catalog.setName("Concreto");

        MaterialDocElement doc = new MaterialDocElement();
        doc.setCatalogId(3L);
        doc.setName("Madeira");

        when(catalogSearch.findInCatalog(eq(3L), eq(Material.class))).thenReturn(catalog);

        assertFalse(syncService.inSync(doc, DocElementEnum.MATERIAL));
    }

    @Test
    void inSync_marca_shouldReturnTrueWhenNameMatchesIgnoringCase() {
        Marca catalog = new Marca();
        catalog.setName("Tramontina");

        MarcaDocElement doc = new MarcaDocElement();
        doc.setCatalogId(4L);
        doc.setName("tramontina");

        when(catalogSearch.findInCatalog(eq(4L), eq(Marca.class))).thenReturn(catalog);

        assertTrue(syncService.inSync(doc, DocElementEnum.MARCA));
    }

    @Test
    void inSync_marca_shouldReturnFalseWhenNameDiffers() {
        Marca catalog = new Marca();
        catalog.setName("Tramontina");

        MarcaDocElement doc = new MarcaDocElement();
        doc.setCatalogId(4L);
        doc.setName("Outra");

        when(catalogSearch.findInCatalog(eq(4L), eq(Marca.class))).thenReturn(catalog);

        assertFalse(syncService.inSync(doc, DocElementEnum.MARCA));
    }
}
