import { ComponentFixture, TestBed } from '@angular/core/testing';

import { BasePage } from '@testing';

import { OrganisationDetailsChangeRow } from '../../update-organisation-account-review-task-content';
import { OrganisationDetailsChangesComponent } from './organisation-details-changes.component';

describe('OrganisationDetailsChangesComponent', () => {
  let component: OrganisationDetailsChangesComponent;
  let fixture: ComponentFixture<OrganisationDetailsChangesComponent>;
  let page: Page;

  const rows: OrganisationDetailsChangeRow[] = [
    { field: 'Organisation name', currentValue: ['TEST_NAME'], changedValue: ['TEST_NEW_NAME'] },
    { field: 'Postcode', currentValue: ['TEST_PC'], changedValue: null },
    { field: 'Address', currentValue: ['TEST_LINE_1', 'TEST_LINE_2'], changedValue: null },
    { field: 'Company Registration Number', currentValue: ['TEST_REG_NUM'], changedValue: [] },
  ];

  class Page extends BasePage<OrganisationDetailsChangesComponent> {
    get heading(): string {
      return this.query<HTMLHeadingElement>('h2').textContent.trim();
    }

    get columnHeaders(): string[] {
      return this.queryAll<HTMLTableCellElement>('thead th').map((cell) => cell.textContent.trim());
    }

    get bodyRows(): HTMLTableRowElement[] {
      return this.queryAll<HTMLTableRowElement>('tbody tr');
    }

    cellsOf(row: HTMLTableRowElement): string[] {
      return Array.from(row.querySelectorAll('th, td')).map((cell) => cell.textContent.trim());
    }

    get changedCells(): HTMLTableCellElement[] {
      return this.queryAll<HTMLTableCellElement>('.esos-changes-table__cell--changed');
    }
  }

  beforeEach(() => {
    TestBed.configureTestingModule({ imports: [OrganisationDetailsChangesComponent] });

    fixture = TestBed.createComponent(OrganisationDetailsChangesComponent);
    component = fixture.componentInstance;
    fixture.componentRef.setInput('rows', rows);
    page = new Page(fixture);
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should render the default heading and the three column headers', () => {
    expect(page.heading).toEqual('Organisation details');
    expect(page.columnHeaders).toEqual(['Field', 'Current value', 'Changed value']);
  });

  it('should render one row per change row', () => {
    expect(page.bodyRows.length).toEqual(rows.length);
    expect(page.bodyRows.length).toEqual(4);
  });

  it('should render the field name as a row header for accessibility', () => {
    const rowHeader = page.bodyRows[0].querySelector('th');

    expect(rowHeader.getAttribute('scope')).toEqual('row');
    expect(rowHeader.textContent.trim()).toEqual('Organisation name');
  });

  it('should render the current and changed values', () => {
    expect(page.cellsOf(page.bodyRows[0])).toEqual(['Organisation name', 'TEST_NAME', 'Changed to TEST_NEW_NAME']);
  });

  it('should render multi-line values on separate lines', () => {
    expect(page.bodyRows[2].querySelectorAll('td')[0].innerHTML).toContain('<br>');
  });

  it('should highlight only the cells that changed', () => {
    expect(page.changedCells.length).toEqual(2);
    expect(page.changedCells[0].textContent).toContain('TEST_NEW_NAME');
  });

  it('should highlight a removed value as an empty changed cell', () => {
    const removedCell = page.bodyRows[3].querySelectorAll('td')[1];

    expect(removedCell.classList).toContain('esos-changes-table__cell--changed');
    expect(removedCell.querySelector('.govuk-visually-hidden').textContent.trim()).toEqual('Removed');
  });

  it('should not render a trailing line break after the last line', () => {
    const addressCell = page.bodyRows[2].querySelectorAll('td')[0];

    expect(addressCell.querySelectorAll('br').length).toEqual(1);
  });

  it('should announce a change to screen readers rather than relying on colour alone', () => {
    const visuallyHidden = page.changedCells[0].querySelector('.govuk-visually-hidden');

    expect(visuallyHidden).toBeTruthy();
    expect(visuallyHidden.textContent.trim()).toEqual('Changed to');
  });

  it('should not announce a change on unchanged cells', () => {
    const unchangedCell = page.bodyRows[1].querySelectorAll('td')[1];

    expect(unchangedCell.querySelector('.govuk-visually-hidden')).toBeNull();
    expect(unchangedCell.textContent.trim()).toEqual('');
  });

  it('should accept a custom heading', () => {
    fixture.componentRef.setInput('heading', 'TEST_HEADING');
    fixture.detectChanges();

    expect(page.heading).toEqual('TEST_HEADING');
  });

  it('should render an empty table body when there are no rows', () => {
    fixture.componentRef.setInput('rows', []);
    fixture.detectChanges();

    expect(page.bodyRows.length).toEqual(0);
    expect(page.columnHeaders.length).toEqual(3);
  });
});
